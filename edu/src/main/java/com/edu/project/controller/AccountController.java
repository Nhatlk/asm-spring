package com.edu.project.controller;

import com.edu.project.entity.Account;
import com.edu.project.service.AccountService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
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
    private AccountService accountService;

    // 1. Hiển thị trang Đăng nhập (GET /auth/login)
    @GetMapping("/auth/login")
    public String showLoginForm() {
        return "account/login";
    }

    // 2. Xử lý Đăng nhập (POST /auth/login)
    @PostMapping("/auth/login")
    public String processLogin(@RequestParam("username") String username,
                            @RequestParam("password") String password,
                            HttpSession session,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        Account acc = accountService.findByUsername(username.trim());

        if (acc == null || !acc.getPassword().equals(password)) {
            model.addAttribute("error", "Tên đăng nhập hoặc mật khẩu không chính xác!");
            model.addAttribute("username", username);
            return "account/login";
        }

        if (!acc.getActive()) {
            model.addAttribute("error", "Tài khoản này hiện đang bị khóa (Inactive), không thể đăng nhập!");
            model.addAttribute("username", username);
            return "account/login";
        }


        // Lưu thông tin tài khoản vào Session
        session.setAttribute("currentUser", acc);
        redirectAttributes.addFlashAttribute("successMessage", "Xin chào, " + acc.getFullname() + "!");



        // Nếu trước đó bị Interceptor chặn lại tại một URL bảo mật, quay lại đúng URL đó
        String securityUri = (String) session.getAttribute("securityUri");
        if (securityUri != null) {
            session.removeAttribute("securityUri");
            return "redirect:" + securityUri;
        }


        return "redirect:/home/index";
    }

    // 3. Đăng xuất (GET /auth/logout)
    @GetMapping("/auth/logout")
    public String logout(HttpSession session) {
        session.removeAttribute("currentUser");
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
        // Kiểm tra trùng tên đăng nhập
        if (accountService.existsByUsername(account.getUsername())) {
            result.rejectValue("username", "error.account", "Tên đăng nhập này đã tồn tại!");
        }

        // Kiểm tra mật khẩu xác nhận
        if (account.getPassword() != null && !account.getPassword().equals(confirmPassword)) {
            model.addAttribute("confirmError", "Mật khẩu xác nhận không khớp!");
            return "account/sign-up";
        }

        if (result.hasErrors()) {
            return "account/sign-up";
        }

        accountService.registerNewStudent(account);
        redirectAttributes.addFlashAttribute("successMessage",
                "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");
        return "redirect:/auth/login";
    }
}