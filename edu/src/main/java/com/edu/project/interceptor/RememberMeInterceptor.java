package com.edu.project.interceptor;

import com.edu.project.dto.UserInfo;
import com.edu.project.service.cookie.CookieService;
import com.edu.project.service.rememberMe.RememberMeService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RememberMeInterceptor implements HandlerInterceptor {

    @Autowired
    private RememberMeService rememberMeService;

    @Autowired
    private CookieService cookieService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        var session = request.getSession();

        if (session.getAttribute("currentUser") == null && request.getCookies() != null) {
            // for (Cookie c : request.getCookies()) {
            //     if (RememberMeService.COOKIE_NAME.equals(c.getName())) {
            //         UserInfo user = rememberMeService.autoLoginAndRotate(c.getValue());
            //         if (user != null) {
            //             session.setAttribute("currentUser", user);
            //         }
            //         break;
            //     }
            // }
            Cookie cookie = cookieService.get(RememberMeService.COOKIE_NAME);
            if (cookie != null) {
                UserInfo user = rememberMeService.autoLoginAndRotate(cookie.getValue());
                if (user != null) {
                    session.setAttribute("currentUser", user);
                }
            }
        }
        return true; // Luôn cho đi tiếp sang AuthInterceptor
    }
}