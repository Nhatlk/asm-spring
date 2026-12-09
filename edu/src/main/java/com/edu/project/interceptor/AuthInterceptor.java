package com.edu.project.interceptor;


import com.edu.project.dto.UserInfoDto;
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
        UserInfoDto user = (UserInfoDto) session.getAttribute("currentUser");

        // 1. Chưa đăng nhập -> Lưu URL quay lại (kèm query string, tránh lưu POST gây lỗi 405)
        if (user == null) {
            if ("GET".equalsIgnoreCase(request.getMethod())) {
                String query = request.getQueryString();
                String fullUri = (query != null && !query.isEmpty()) ? uri + "?" + query : uri;
                session.setAttribute("securityUri", fullUri);
            } else if ("/booking/checkout".equals(uri)) {
                session.setAttribute("securityUri", "/cart/view");
            }

            String msg = URLEncoder.encode("Vui lòng đăng nhập!", StandardCharsets.UTF_8);
            //URLencoder cho phép mã hóa thành UTF8
            response.sendRedirect("/auth/login?message=" + msg);
            return false;
        }

        // 2. Chặn truy cập /admin/** nếu không phải ADMIN
        if (uri.startsWith("/admin") && !user.isAdmin()) {
            String msg = URLEncoder.encode("Bạn không có quyền truy cập khu vực Quản trị (ADMIN)!", StandardCharsets.UTF_8);
            response.sendRedirect("/auth/login?message=" + msg);
            return false;
        }

        // 3. Chặn truy cập /consultant/** nếu không phải CONSULTANT hoặc ADMIN
        if (uri.startsWith("/consultant") && !user.isConsultant() && !user.isAdmin()) {
            String msg = URLEncoder.encode("Khu vực này chỉ dành cho Chuyên viên tư vấn!", StandardCharsets.UTF_8);
            response.sendRedirect("/auth/login?message=" + msg);
            return false;
        }

        // 4. Chỉ STUDENT mới được vào khu vực đặt lịch cá nhân /booking/**
        if (uri.startsWith("/booking") && !user.isStudent()) {
            String msg = URLEncoder.encode("Chức năng đặt lịch chỉ dành cho Sinh viên!", StandardCharsets.UTF_8);
            response.sendRedirect("/home/index?message=" + msg);
            return false;
        }

        return true;
    }
}