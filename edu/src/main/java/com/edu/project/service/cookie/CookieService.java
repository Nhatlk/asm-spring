package com.edu.project.service.cookie;


import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Service
public class CookieService {

    @Autowired
    private HttpServletRequest request;

    @Autowired
    private HttpServletResponse response;

    // Đọc giá trị chuỗi của Cookie (không giải mã Base64)
    public String getRawValue(String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equalsIgnoreCase(name)) {
                    return cookie.getValue();
                }
            }
        }
        return "";
    }
    // Đọc đối tượng Cookie theo tên
    public Cookie get(String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equalsIgnoreCase(name)) {
                    return cookie;
                }
            }
        }
        return null;
    }

    // Đọc giá trị chuỗi của Cookie (tự động giải mã Base64)
    public String getValue(String name) {
        Cookie cookie = get(name);
        if (cookie != null) {
            return new String(Base64.getDecoder().decode(cookie.getValue()));
        }
        return "";
    }

    // Tạo và gửi Cookie xuống trình duyệt (mã hóa Base64 để tránh lỗi ký tự đặc biệt)
    public Cookie add(String name, String value, int hours) {
        String encodedValue = Base64.getEncoder().encodeToString(value.getBytes());
        Cookie cookie = new Cookie(name, encodedValue);
        cookie.setMaxAge(hours * 60 * 60);
        cookie.setPath("/");
        response.addCookie(cookie);
        return cookie;
    }

    // Xóa Cookie khỏi trình duyệt
    public void remove(String name) {
        add(name, "", 0);
    }





    // Trong class CookieService:
    @Value ("${app.cookie.secure:false}")
    private boolean cookieSecure;

    public void addSecureCookie(String name, String value, int maxAgeSeconds) {
        ResponseCookie cookie = ResponseCookie.from(name, value)
                .httpOnly(true)          // Chặn JavaScript (XSS) đọc cookie
                .secure(cookieSecure)    // Chỉ gửi qua HTTPS (khi bật true)
                .sameSite("Lax")       // Chống CSRF, vẫn giữ phiên khi bấm link từ email
                .path("/")
                .maxAge(maxAgeSeconds)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    public void removeSecureCookie(String name) {
        ResponseCookie cookie = ResponseCookie.from(name, "")
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}