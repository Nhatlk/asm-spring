package com.edu.project.controller;

import com.edu.project.dto.BookingFormDto;
import com.edu.project.dto.CartItemDto;
import com.edu.project.dto.UserInfoDto;
import com.edu.project.entity.Booking;
import com.edu.project.entity.Consultant;
import com.edu.project.entity.ConsultationPackage;
import com.edu.project.service.BookingService;
import com.edu.project.service.ConsultationService;
import com.edu.project.service.cart.CartService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/booking")
public class BookingController {

    @Autowired
    private ConsultationService consultationService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private CartService cartService;

    @ModelAttribute("packages")
    public List<ConsultationPackage> populatePackages() {
        return consultationService.getAllPackages();
    }

    @ModelAttribute("consultants")
    public List<Consultant> populateConsultants() {
        return consultationService.getAllConsultants();
    }

    @ModelAttribute("timeSlots")
    public List<String> populateTimeSlots() {
        return List.of(
                "08:00 - 09:00",
                "09:30 - 10:30",
                "14:00 - 15:00",
                "15:30 - 16:30",
                "19:30 - 20:30 (Online)");
    }

    // 1. Mở form đặt lịch lẻ (GET /booking/form)
    @GetMapping("/form")
    public String showForm(@RequestParam(value = "packageId", required = false) Integer packageId,
            HttpSession session,
            Model model) {
        BookingFormDto form = new BookingFormDto();

        if (packageId != null && consultationService.getPackageById(packageId) != null) {
            form.setConsultationPackageId(packageId);
        }

        // Tự động điền sẵn họ tên và email nếu người dùng đã đăng nhập
        UserInfoDto user = (UserInfoDto) session.getAttribute("currentUser");
        if (user != null) {
            form.setFullName(user.getFullname());
            form.setEmail(user.getEmail());
        }

        model.addAttribute("bookingForm", form);
        return "booking/form";
    }

    // 2. Xử lý đặt lịch từ Form -> Lưu xuống SQL Server (POST /booking/save)
    @PostMapping("/save")
    public String saveBooking(@Valid @ModelAttribute("bookingForm") BookingFormDto bookingForm,
            BindingResult result,
            HttpSession session,
            RedirectAttributes redirectAttributes,
            Model model) {
        if (result.hasErrors()) {
            model.addAttribute("errorMessage", "Thông tin đặt lịch chưa hợp lệ, vui lòng kiểm tra các mục báo đỏ!");
            return "booking/form";
        }

        UserInfoDto user = (UserInfoDto) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/auth/login";
        }

        // Chuyển thông tin form thành 1 mục để dùng chung luồng lưu DB của
        // BookingService
        CartItemDto singleItem = CartItemDto.builder()
                .packageId(bookingForm.getConsultationPackageId())
                .consultantId(bookingForm.getConsultantId())
                .preferredDate(bookingForm.getPreferredDate())
                .preferredTime(bookingForm.getPreferredTime())
                .quantity(1)
                .build();

        bookingService.checkoutFromCart(user.getId(), List.of(singleItem), bookingForm.getNote());
        redirectAttributes.addFlashAttribute("successMessage",
                "Đặt lịch tư vấn thành công cho sinh viên: " + user.getFullname() + "!");
        return "redirect:/booking/list";
    }

    // 3. Xác nhận đặt lịch từ Giỏ hàng (POST /booking/checkout)
    @PostMapping("/checkout")
    public String checkoutCart(@RequestParam(value = "note", required = false) String note,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        UserInfoDto user = (UserInfoDto) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/auth/login";
        }

        if (cartService.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Giỏ đặt lịch đang trống!");
            return "redirect:/cart/view";
        }

        bookingService.checkoutFromCart(user.getId(), cartService.getItems(), note);
        cartService.clear();

        redirectAttributes.addFlashAttribute("successMessage", "Xác nhận đặt lịch từ giỏ hàng thành công!");
        return "redirect:/booking/list";
    }

    // 4. Hiển thị danh sách lịch đã đặt theo vai trò (GET /booking/list)
    @GetMapping("/list")
    public String listBookings(HttpSession session, Model model) {
        UserInfoDto user = (UserInfoDto) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/auth/login";
        }

        if (user.isAdmin()) {
            model.addAttribute("bookings", bookingService.getAllBookings());
        } else {
            model.addAttribute("bookings", bookingService.getBookingsByAccountId(user.getId()));
        }
        return "booking/list";
    }

    // 5. Hủy lịch đặt (GET /booking/cancel/{id})
    @GetMapping("/cancel/{id}")
    public String cancelBooking(@PathVariable("id") Integer id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        UserInfoDto user = (UserInfoDto) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/auth/login";
        }

        boolean cancelled = bookingService.cancelBooking(id, user.getId());
        if (cancelled) {
            redirectAttributes.addFlashAttribute("successMessage", "Đã hủy lịch đặt #BK0" + id + " thành công!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Không thể hủy lịch đặt này!");
        }
        return "redirect:/booking/list";
    }

    // 6. Xem chi tiết 1 lịch đặt — có chặn xem trộm đơn người khác (GET
    // /booking/detail/{id})
    @GetMapping("/detail/{id}")
    public String viewBookingDetail(@PathVariable("id") Integer id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        UserInfoDto user = (UserInfoDto) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/auth/login";
        }

        Booking booking = bookingService.getBookingDetailForUser(id, user);
        if (booking == null) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Không tìm thấy lịch đặt #BK0" + id + " hoặc bạn không có quyền xem lịch này!");
            return "redirect:/booking/list";
        }

        model.addAttribute("booking", booking);
        model.addAttribute("totalAmount", bookingService.getTotalAmount(booking));
        return "booking/detail";
    }

    // 7. Danh sách các gói tư vấn đã từng đặt của sinh viên (GET
    // /booking/my-packages)
    @GetMapping("/my-packages")
    public String myBookedPackages(HttpSession session, Model model) {
        UserInfoDto user = (UserInfoDto) session.getAttribute("currentUser");
        if (user == null) {
            return "redirect:/auth/login";
        }

        model.addAttribute("bookedPackages", bookingService.getBookedPackagesByAccountId(user.getId()));
        return "booking/my-packages";
    }
}