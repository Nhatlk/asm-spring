package com.edu.project.controller;

import com.edu.project.dto.UserInfoDto;
import com.edu.project.entity.BookingDetail;
import com.edu.project.service.BookingService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/consultant")
public class ConsultantController {

    @Autowired
    private BookingService bookingService;

    @GetMapping("/schedule")
    public String viewSchedule(HttpSession session, Model model) {
        UserInfoDto user = (UserInfoDto) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/auth/login";
        }

        List<BookingDetail> schedules;
        if (user.isConsultant() && user.getConsultantId() != null) {
            schedules = bookingService.getScheduleByConsultantId(user.getConsultantId());
        } else {
            schedules = bookingService.getAllBookingDetails();
        }

        model.addAttribute("schedules", schedules);
        return "consultant/schedule";
    }

    @PostMapping("/booking/status")
    public String updateBookingStatus(@RequestParam("bookingId") Integer bookingId,
            @RequestParam("status") String status,
            RedirectAttributes ra) {
        boolean updated = bookingService.updateStatusSafely(bookingId, status);
        if (updated) {
            ra.addFlashAttribute("successMessage",
                    "Đã cập nhật trạng thái lịch #BK0" + bookingId + " thành " + status + "!");
        } else {
            ra.addFlashAttribute("errorMessage",
                    "Không thể chuyển trạng thái lịch #BK0" + bookingId + " sang " + status + "!");
        }
        return "redirect:/consultant/schedule";
    }

    @PostMapping("/detail/toggle-paid/{id}")
    public String togglePaid(@PathVariable("id") Integer detailId, RedirectAttributes ra) {
        bookingService.togglePaidStatus(detailId);
        ra.addFlashAttribute("successMessage", "Đã cập nhật trạng thái thanh toán!");
        return "redirect:/consultant/schedule";
    }
}