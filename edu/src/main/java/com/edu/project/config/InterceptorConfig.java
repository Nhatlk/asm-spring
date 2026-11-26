package com.edu.project.config;

import com.edu.project.interceptor.AuthInterceptor;
import com.edu.project.interceptor.LogInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class InterceptorConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Autowired
    private LogInterceptor logInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 1. Ghi log toàn bộ thao tác đặt lịch, tài khoản, quản trị
        registry.addInterceptor(logInterceptor)
                .addPathPatterns("/booking/**", "/account/**", "/admin/**");

        // 2. Chặn kiểm tra đăng nhập & phân quyền
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/booking/**", "/account/**", "/admin/**")
                .excludePathPatterns(
                        "/account/sign-up",
                        "/account/forgot-password",
                        "/auth/**",
                        "/home/**",
                        "/consultation/**",
                        "/css/**", "/js/**", "/images/**"
                );
    }
}