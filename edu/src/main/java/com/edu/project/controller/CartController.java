package com.edu.project.controller;

import com.edu.project.entity.Consultant;
import com.edu.project.service.ConsultationService;
import com.edu.project.service.cart.CartService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ConsultationService consultationService;

    @GetMapping({ "/view", "/index" })
    public String viewCart(Model model) {
        model.addAttribute("cartItems", cartService.getItems());
        model.addAttribute("totalCount", cartService.getTotalCount());
        model.addAttribute("totalAmount", cartService.getTotalAmount());
        model.addAttribute("consultants", consultationService.getAllConsultants());
        model.addAttribute("timeSlots", java.util.List.of(
            "08:00 - 09:00",
            "09:30 - 10:30",
            "14:00 - 15:00",
            "15:30 - 16:30",
            "19:30 - 20:30 (Online)"));
        return "cart/view";
    }

    @GetMapping("/add/{id}")
    public String addToCart(@PathVariable("id") Integer packageId, RedirectAttributes ra) {
        cartService.add(packageId);
        ra.addFlashAttribute("successMessage", "Đã thêm gói tư vấn vào giỏ đặt lịch!");
        return "redirect:/cart/view";
    }

    @PostMapping("/update")
    public String updateCart(@RequestParam("packageId") Integer packageId,
            @RequestParam("quantity") int quantity) {
        cartService.update(packageId, quantity);
        return "redirect:/cart/view";
    }

    // Cập nhật chuyên viên, ngày và khung giờ mong muốn ngay trong giỏ (CART-01)
    @PostMapping("/update-schedule")
    public String updateSchedule(@RequestParam("packageId") Integer packageId,
            @RequestParam(value = "consultantId", required = false) Integer consultantId,
            @RequestParam(value = "preferredDate", required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate preferredDate,
            @RequestParam(value = "preferredTime", required = false) String preferredTime) {
        String consultantName = null;
        if (consultantId != null) {
            Consultant con = consultationService.getConsultantById(consultantId);
            if (con != null) {
                consultantName = con.getConsultantName();
            }
        }
        cartService.updateSchedule(packageId, consultantId, consultantName, preferredDate, preferredTime);
        return "redirect:/cart/view";
    }

    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable("id") Integer packageId) {
        cartService.remove(packageId);
        return "redirect:/cart/view";
    }

    @GetMapping("/clear")
    public String clearCart() {
        cartService.clear();
        return "redirect:/cart/view";
    }
}