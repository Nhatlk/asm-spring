package com.edu.project.controller;

import com.edu.project.dto.UserInfoDto;
import com.edu.project.entity.Account;
import com.edu.project.service.AccountService;
import com.edu.project.service.cart.CartService;
import com.edu.project.service.cookie.*;
import com.edu.project.service.mail.MailServiceImpl;
import com.edu.project.service.rememberMe.RememberMeService;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AccountController {
    @Autowired
    private RememberMeService rememberMeService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private CookieService cookieService;

    @Autowired
    private MailServiceImpl mailService;

    @Autowired
    private HttpServletRequest request;

    @Autowired CartService cartService;


    // 1. Hiển thị trang Đăng nhập (GET /auth/login)
    @GetMapping("/auth/login")
    public String showLoginForm(Model model) {
        //model.addAttribute("savedUsername", cookieService.getValue("user"));
        return "account/login";
    }

    // 2. Xử lý Đăng nhập + Remember Me (POST /auth/login)
    @PostMapping("/auth/login")
    public String processLogin(@RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam(name = "remember", defaultValue = "false") boolean remember,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        Account acc = accountService.login(username.trim(), password);

        if (acc == null) {
            model.addAttribute("error", "Tên đăng nhập hoặc mật khẩu không chính xác!");
            model.addAttribute("savedUsername", username);
            return "account/login";
        }

        if (!Boolean.TRUE.equals(acc.getActive())) {
            model.addAttribute("error", "Tài khoản này hiện đang bị khóa (Inactive), không thể đăng nhập!");
            model.addAttribute("savedUsername", username);
            return "account/login";
        }

        // Xử lý Remember Me (Lưu cookie 10 ngày = 240 giờ)
        if (remember) {
            // cookieService.add("user", username.trim(), 240);
            // cookieService.add("pass", password, 240);
            rememberMeService.clearCurrentDevice(cookieService.getRawValue(RememberMeService.COOKIE_NAME));
            rememberMeService.createRememberMe(acc);
        } else {
            // cookieService.remove("user");
            // cookieService.remove("pass");
            rememberMeService.clearCurrentDevice(cookieService.getRawValue(RememberMeService.COOKIE_NAME));
        }

        // Chuyển sang DTO UserInfo gọn nhẹ trước khi lưu Session
        UserInfoDto userInfo = UserInfoDto.fromAccount(acc);
        System.out.println("Session ID cũ:  " + session.getId());
        request.changeSessionId(); // Giữ nguyên dữ liệu session nhưng cấp mã JSESSIONID mới toanh
        System.out.println("Session ID mới: " + session.getId());
        session.setAttribute("currentUser", userInfo);

        // Gộp giỏ hàng tạm (RAM) của Guest vào bảng CartItems (DB)
        cartService.mergeGuestCartToDb(acc.getId());
        
        redirectAttributes.addFlashAttribute("successMessage", "Xin chào, " + userInfo.getFullname() + "!");

        // Quay lại URL bảo mật trước đó nếu bị AuthInterceptor chặn
        String securityUri = (String) session.getAttribute("securityUri");
        if (securityUri != null) {
            session.removeAttribute("securityUri");
            return "redirect:" + securityUri;
        }

        return "redirect:/home/index";
    }

    // 3. Đăng xuất (GET /auth/logout)asfsafsa
    @GetMapping("/auth/logout")
    public String logout(HttpSession session) {
        // session.removeAttribute("currentUser");
        rememberMeService.clearCurrentDevice(cookieService.getRawValue(RememberMeService.COOKIE_NAME));
        session.invalidate();
        return "redirect:/auth/login";
    }

    // 4. Hiển thị trang Đăng ký (GET /account/sign-up)
    @GetMapping("/account/sign-up")
    public String showSignUpForm(Model model) {
        model.addAttribute("account", new Account());
        return "account/sign-up";
    }

    // 5. Xử lý Đăng ký có Validation (POST /account/sign-up)
    @PostMapping("/account/sign-up")
    public String processSignUp(@Valid @ModelAttribute("account") Account account,
            BindingResult result,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (accountService.existsByUsername(account.getUsername())) {
            result.rejectValue("username", "error.account", "Tên đăng nhập này đã tồn tại!");
        }

        if (accountService.existsByEmail(account.getEmail())) {
            result.rejectValue("email", "error.account", "Email này đã được sử dụng!");
        }

        boolean passwordMismatch = account.getPassword() != null && !account.getPassword().equals(confirmPassword);
        if (passwordMismatch) {
            model.addAttribute("confirmError", "Mật khẩu xác nhận không khớp!");
        }

        if (result.hasErrors() || passwordMismatch) {
            return "account/sign-up";
        }
        accountService.registerNewStudent(account);
        mailService.sendWelcomeAccount(account);
        redirectAttributes.addFlashAttribute("successMessage",
                "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
        return "redirect:/auth/login";
    }
}