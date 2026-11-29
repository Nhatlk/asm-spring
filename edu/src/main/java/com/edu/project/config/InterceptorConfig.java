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
                // 1. Đăng ký LogInterceptor chạy trước để ghi nhận request
                registry.addInterceptor(logInterceptor)
                                .addPathPatterns("/booking/**", "/account/**", "/consultant/**", "/admin/**");

                // 2. Đăng ký AuthInterceptor chạy sau để kiểm tra đăng nhập & phân quyền
                registry.addInterceptor(authInterceptor)
                                .addPathPatterns("/booking/**", "/account/**", "/consultant/**", "/admin/**")
                                .excludePathPatterns(
                                                "/account/sign-up",
                                                "/account/forgot-password",
                                                "/auth/**",
                                                "/home/**",
                                                "/consultation/**",
                                                "/css/**", "/js/**", "/images/**");
        }
}