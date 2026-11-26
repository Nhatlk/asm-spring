package com.edu.project.interceptor;


import com.edu.project.entity.Account;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession();
        Account user = (Account) session.getAttribute("currentUser");

        // 1. Chưa đăng nhập -> Lưu lại URL định vào (securityUri) và chuyển hướng về trang Login
        if (user == null) {
            session.setAttribute("securityUri", uri);
            String msg = URLEncoder.encode("Vui lòng đăng nhập để sử dụng chức năng này!", StandardCharsets.UTF_8);
            response.sendRedirect("/auth/login?message=" + msg);
            return false;
        }

        // 2. Đã đăng nhập nhưng không phải ADMIN mà cố truy cập /admin/**
        if (uri.startsWith("/admin") && !"ADMIN".equalsIgnoreCase(user.getRole())) {
            String msg = URLEncoder.encode("Bạn không có quyền truy cập khu vực Quản trị (ADMIN)!", StandardCharsets.UTF_8);
            response.sendRedirect("/auth/login?message=" + msg);
            return false;
        }

        return true;
    }
}