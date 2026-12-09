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
                UserInfoDto user = rememberMeService.autoLoginAndRotate(cookie.getValue());
                if (user != null) {
                    session.setAttribute("currentUser", user);
                    cartService.mergeGuestCartToDb(user.getId()); // Gộp giỏ tạm nếu có
                    // Cửa 1 (AccountController — POST /auth/login): Khi người dùng tự nhập tài khoản/mật khẩu.
                    //  Cửa 2 (RememberMeInterceptor): Khi session hết hạn 15 phút và hệ thống tự khôi phục currentUser từ cookie remember_me — luồng này không hề đi qua AccountController.
                }
            }
        }
        return true; // Luôn cho đi tiếp sang AuthInterceptor
    }
}