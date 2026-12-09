package com.edu.project.interceptor;

import com.edu.project.dto.UserInfoDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class LogInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession(false); // false not false cho biến 
                                    // false: chỉ kiểm tra xem có session nào chưa, chưa thì trả về null ko tạo mới
        UserInfoDto user = (session != null) ? (UserInfoDto) session.getAttribute("currentUser") : null;

        String actor = (user != null) ? user.getUsername() + " (" + user.getRole() + ")" : "Guest";
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        System.out.println("📌 [LOG] " + time + " | URI: " + uri + " | User: " + actor);
        return true;
    }
}