package com.edu.project.interceptor;

import com.edu.project.dto.UserInfoDto;
import com.edu.project.service.cart.CartService;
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

    @Autowired
    private CartService cartService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        var session = request.getSession(false);
        // nếu có session & logined thì cho đi tiếp
        if (session != null && session.getAttribute("currentUser") != null) {
            return true;
        }

        // 2. Chưa đăng nhập -> chỉ kiểm tra cookie remember_me, không tự ý tạo session
        if (request.getCookies() != null) {
            Cookie cookie = cookieService.get(RememberMeService.COOKIE_NAME);
            if (cookie != null) {
                UserInfoDto user = rememberMeService.autoLoginAndRotate(cookie.getValue());
                if (user != null) {
                    boolean hadGuestSession = (session != null);
                    // Chỉ tạo session khi auto-login thành công
                    if (session == null) {
                        session = request.getSession(true);
                    }
                    session.setAttribute("currentUser", user);

                    // Chỉ cần merge nếu trước đó Guest đã có session (có thể đã thêm giỏ tạm)
                    if (hadGuestSession) {
                        cartService.mergeGuestCartToDb(user.getId());
                    }
                }
            }
        }
        return true; // Luôn cho đi tiếp sang AuthInterceptor
    }
}