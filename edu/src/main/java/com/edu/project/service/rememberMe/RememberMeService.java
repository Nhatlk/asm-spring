package com.edu.project.service.rememberMe;

import com.edu.project.dto.UserInfoDto;
import com.edu.project.entity.Account;
import com.edu.project.entity.PersistentLogin;
import com.edu.project.repo.PersistentLoginRepo;
import com.edu.project.service.cookie.CookieService;
import com.edu.project.utils.TokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RememberMeService {

    public static final String COOKIE_NAME = "remember_me";
    public static final int EXPIRE_DAYS = 10;
    public static final int EXPIRE_SECONDS = EXPIRE_DAYS * 24 * 60 * 60;

    @Autowired
    private PersistentLoginRepo persistentLoginRepo;

    @Autowired
    private CookieService cookieService;

    // 1. Cấp Series + Token mới khi user đăng nhập và tick Remember Me
    public void createRememberMe(Account account) {
        // Account accRef = accountRepo.getReferenceById(userInfo.getId()); // Không chạy SELECT
        //Thay vì gọi findById (tốn thêm 1 câu SELECT xuống DB), bạn dùng getReferenceById để JPA tạo một đối tượng proxy nhẹ chỉ chứa đúng id:

        String series = TokenUtil.generateToken();
        String rawToken = TokenUtil.generateToken();

        PersistentLogin record = PersistentLogin.builder()
                .series(series)
                .account(account)
                .tokenHash(TokenUtil.sha256(rawToken)) // Mức 1: Chỉ lưu hash vào DB
                .lastUsed(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusDays(EXPIRE_DAYS))
                .build();

        persistentLoginRepo.save(record);
        // Mức 2: Gửi xuống Cookie đủ 3 cờ bảo mật
        cookieService.addSecureCookie(COOKIE_NAME, series + ":" + rawToken, EXPIRE_SECONDS);
    }

    // 2. Xác thực + Xoay vòng Token + Phát hiện đánh cắp (Mức 3 & 4)
    @Transactional
    public UserInfoDto autoLoginAndRotate(String cookieValue) {
        if (cookieValue == null || !cookieValue.contains(":")) {
            return null;
        }
        //Step1: Server send ->  Set-Cookie: remember_me=550e8400-e29b-41d4-a716-446655440000:9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d; Path=/; Max-Age=864000; HttpOnly; SameSite=Lax
        //Setp2: Client send -> Cookie: remember_me=550e8400-e29b-41d4-a716-446655440000:9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d
        //Step3: Server check -> 550e8400-e29b-41d4-a716-446655440000:9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d
        String[] parts = cookieValue.split(":", 2);
        String series = parts[0];
        String rawToken = parts[1];

        PersistentLogin record = persistentLoginRepo.findById(series).orElse(null);
        if (record == null) {
            cookieService.removeSecureCookie(COOKIE_NAME);
            return null;
        }

        // Kiểm tra hết hạn hoặc tài khoản bị khóa
        Account acc = record.getAccount();
        if (record.getExpiresAt().isBefore(LocalDateTime.now()) || !Boolean.TRUE.equals(acc.getActive())) {
            persistentLoginRepo.delete(record);
            cookieService.removeSecureCookie(COOKIE_NAME);
            return null;
        }

        // MỨC 4: CÙNG SERIES NHƯNG SAI TOKEN -> PHÁT HIỆN BỊ ĐÁNH CẮP!
        String incomingHash = TokenUtil.sha256(rawToken);
        if (!record.getTokenHash().equals(incomingHash)) {
            System.err.println(">>> [SECURITY ALERT] Phát hiện nghi vấn đánh cắp Remember-Me token của user: " + acc.getUsername());
            // Xóa sạch toàn bộ phiên Remember Me trên MỌI thiết bị của user này
            persistentLoginRepo.deleteByAccountId(acc.getId());
            cookieService.removeSecureCookie(COOKIE_NAME);
            return null;

        }

        // MỨC 3: KHỚP HOÀN TOÀN -> XOAY VÒNG TOKEN MỚI (giữ nguyên Series)
        String newRawToken = TokenUtil.generateToken();
        record.setTokenHash(TokenUtil.sha256(newRawToken));
        record.setLastUsed(LocalDateTime.now());
        record.setExpiresAt(LocalDateTime.now().plusDays(EXPIRE_DAYS));
        persistentLoginRepo.save(record);

        cookieService.addSecureCookie(COOKIE_NAME, series + ":" + newRawToken, EXPIRE_SECONDS);
        return UserInfoDto.fromAccount(acc);
    }

    // 3. Xóa phiên của đúng thiết bị hiện tại khi Logout
    public void clearCurrentDevice(String cookieValue) {
        if (cookieValue != null && cookieValue.contains(":")) {
            String series = cookieValue.split(":", 2)[0];
            persistentLoginRepo.deleteById(series);
        }
        cookieService.removeSecureCookie(COOKIE_NAME);
    }
}