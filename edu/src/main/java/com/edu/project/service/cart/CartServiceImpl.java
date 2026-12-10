package com.edu.project.service.cart;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.annotation.SessionScope;

import com.edu.project.dto.CartItemDto;
import com.edu.project.dto.UserInfoDto;
import com.edu.project.entity.Account;
import com.edu.project.entity.CartItem;
import com.edu.project.entity.Consultant;
import com.edu.project.entity.ConsultationPackage;
import com.edu.project.repo.accountRepo.AccountRepo; // Đổi đúng tên Repo Account của bạn nếu khác
import com.edu.project.repo.cartItem.CartItemRepo;
import com.edu.project.service.ConsultationService;

import jakarta.servlet.http.HttpSession;

@Service("cartService")
@SessionScope
public class CartServiceImpl implements CartService {

    @Autowired
    private ConsultationService consultationService;

    @Autowired
    private CartItemRepo cartItemRepo;

    @Autowired
    private AccountRepo accountRepo;

    @Autowired
    private HttpSession session;

    // Giỏ hàng tạm trên RAM dành riêng cho Guest (chưa đăng nhập)
    private final Map<Integer, CartItemDto> guestItems = new LinkedHashMap<>();

    // --- HELPER: Kiểm tra đang là Guest (null) hay Customer (accountId) ---
    private Integer getCurrentAccountId() {
        UserInfoDto user = (UserInfoDto) session.getAttribute("currentUser");
        return (user != null) ? user.getId() : null;
    }

    // --- HELPER: Chuyển Entity (DB) -> DTO (View) ---
    private CartItemDto toDto(CartItem entity) {
        ConsultationPackage pkg = entity.getConsultationPackage();
        Consultant con = entity.getConsultant();
        return CartItemDto.builder()
                .packageId(pkg.getId())
                .packageName(pkg.getName())
                .price(pkg.getPrice())
                .duration(pkg.getDuration())
                .quantity(entity.getQuantity())
                .consultantId(con != null ? con.getId() : null)
                .consultantName(con != null ? con.getConsultantName() : null)
                .preferredDate(entity.getPreferredDate())
                .preferredTime(entity.getPreferredTime())
                .build();
    }

    @Override
    public void add(Integer packageId) {
        Integer accountId = getCurrentAccountId();

        // 1. Nhánh GUEST -> Lưu RAM
        if (accountId == null) {
            CartItemDto existing = guestItems.get(packageId);
            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + 1);
            } else {
                ConsultationPackage pkg = consultationService.getPackageById(packageId);
                if (pkg != null) {
                    guestItems.put(packageId, CartItemDto.builder()
                            .packageId(pkg.getId())
                            .packageName(pkg.getName())
                            .price(pkg.getPrice())
                            .duration(pkg.getDuration())
                            .quantity(1)
                            .build());
                }
            }
            return;
        }

        // 2. Nhánh CUSTOMER -> Lưu DB
        CartItem entity = cartItemRepo
                .findByAccountIdAndConsultationPackageId(accountId, packageId)
                .orElse(null);

        if (entity != null) {
            entity.setQuantity(entity.getQuantity() + 1);
            entity.setUpdatedAt(LocalDateTime.now());
            cartItemRepo.save(entity);
        } else {
            ConsultationPackage pkg = consultationService.getPackageById(packageId);
            if (pkg != null) {
                Account accRef = accountRepo.getReferenceById(accountId);
                CartItem newEntity = CartItem.builder()
                        .account(accRef)
                        .consultationPackage(pkg)
                        .quantity(1)
                        .updatedAt(LocalDateTime.now())
                        .build();
                cartItemRepo.save(newEntity);
            }
        }
    }

    @Override
    public void remove(Integer packageId) {
        Integer accountId = getCurrentAccountId();
        if (accountId == null) {
            guestItems.remove(packageId);
        } else {
            cartItemRepo.deleteByAccountIdAndConsultationPackageId(accountId, packageId);
        }
    }

    @Override
    public void update(Integer packageId, int quantity) {
        Integer accountId = getCurrentAccountId();
        if (accountId == null) {
            CartItemDto item = guestItems.get(packageId);
            if (item != null) {
                if (quantity <= 0)
                    guestItems.remove(packageId);
                else
                    item.setQuantity(quantity);
            }
            return;
        }

        if (quantity <= 0) {
            cartItemRepo.deleteByAccountIdAndConsultationPackageId(accountId, packageId);
        } else {
            cartItemRepo.findByAccountIdAndConsultationPackageId(accountId, packageId)
                    .ifPresent(entity -> {
                        entity.setQuantity(quantity);
                        entity.setUpdatedAt(LocalDateTime.now());
                        cartItemRepo.save(entity);
                    });
        }
    }

    @Override
    public void updateSchedule(Integer packageId, Integer consultantId, String consultantName,
            LocalDate preferredDate, String preferredTime) {
        Integer accountId = getCurrentAccountId();
        if (accountId == null) {
            CartItemDto item = guestItems.get(packageId);
            if (item != null) {
                item.setConsultantId(consultantId);
                item.setConsultantName(consultantName);
                item.setPreferredDate(preferredDate);
                item.setPreferredTime(preferredTime);
            }
            return;
        }

        cartItemRepo.findByAccountIdAndConsultationPackageId(accountId, packageId)
                .ifPresent(entity -> {
                    Consultant con = (consultantId != null)
                            ? consultationService.getConsultantById(consultantId)
                            : null;
                    entity.setConsultant(con);
                    entity.setPreferredDate(preferredDate);
                    entity.setPreferredTime(preferredTime);
                    entity.setUpdatedAt(LocalDateTime.now());
                    cartItemRepo.save(entity);
                });
    }

    @Override
    public void clear() {
        Integer accountId = getCurrentAccountId();
        if (accountId == null) {
            guestItems.clear();
        } else {
            cartItemRepo.deleteByAccountId(accountId);
        }
    }

    @Override
    public Collection<CartItemDto> getItems() {
        Integer accountId = getCurrentAccountId();
        if (accountId == null) {
            return guestItems.values();
        }
        return cartItemRepo.findByAccountIdOrderByIdAsc(accountId)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public int getTotalCount() {
        return getItems().stream()
            .filter(Objects::nonNull)
            .mapToInt(item -> item.getQuantity())
            .sum();
    }

    @Override
    public BigDecimal getTotalAmount() {
        return getItems().stream()
            .filter(Objects::nonNull)
            .map(item -> item.getSubtotal())
            .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));

    }

    // --- BƯỚC 4: Gộp giỏ RAM của Guest vào DB khi vừa đăng nhập ---
    @Override
    @Transactional
    public void mergeGuestCartToDb(Integer accountId) {

        if (accountId == null || guestItems.isEmpty()) {
            return;
        }

        Account accRef = accountRepo.getReferenceById(accountId);

        for (CartItemDto guestItem : guestItems.values()) {
            Integer pkgId = guestItem.getPackageId();
            CartItem dbEntity = cartItemRepo
                    .findByAccountIdAndConsultationPackageId(accountId, pkgId)
                    .orElse(null);

            Consultant con = (guestItem.getConsultantId() != null)
                    ? consultationService.getConsultantById(guestItem.getConsultantId())
                    : null;

            if (dbEntity != null) {
                // Đã có trong DB -> Cộng dồn số lượng, giữ lịch mới nếu Guest có chọn
                dbEntity.setQuantity(dbEntity.getQuantity() + guestItem.getQuantity());
                if (con != null)
                    dbEntity.setConsultant(con);
                if (guestItem.getPreferredDate() != null)
                    dbEntity.setPreferredDate(guestItem.getPreferredDate());
                if (guestItem.getPreferredTime() != null)
                    dbEntity.setPreferredTime(guestItem.getPreferredTime());
                dbEntity.setUpdatedAt(LocalDateTime.now());
                cartItemRepo.save(dbEntity);
            } else {
                // Chưa có trong DB -> Insert mới
                ConsultationPackage pkg = consultationService.getPackageById(pkgId);
                if (pkg != null) {
                    CartItem newEntity = CartItem.builder()
                            .account(accRef)
                            .consultationPackage(pkg)
                            .quantity(guestItem.getQuantity())
                            .consultant(con)
                            .preferredDate(guestItem.getPreferredDate())
                            .preferredTime(guestItem.getPreferredTime())
                            .updatedAt(LocalDateTime.now())
                            .build();
                    cartItemRepo.save(newEntity);
                }
            }
        }

        // Gộp xong thì dọn sạch giỏ tạm trên RAM
        guestItems.clear();
    }
}