package com.edu.project.controller;

import com.edu.project.entity.ConsultationCategory;
import com.edu.project.entity.ConsultationPackage;
import com.edu.project.service.BookingService;
import com.edu.project.service.ConsultationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

  @Autowired
  private ConsultationService consultationService;

  @Autowired
  private BookingService bookingService;

  @GetMapping("/report")
  public String report(Model model) {
    var byPackage = bookingService.getRevenueByPackage();
    var byConsultant = bookingService.getRevenueByConsultant();

    long totalSessions = byPackage.stream()
        .mapToLong(r -> r.getTotalBookings() != null ? r.getTotalBookings() : 0)
        .sum();
    java.math.BigDecimal totalRevenue = byPackage.stream()
        .map(r -> r.getTotalRevenue() != null ? r.getTotalRevenue() : java.math.BigDecimal.ZERO)
        .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);

    model.addAttribute("reportByPackage", byPackage);
    model.addAttribute("reportByConsultant", byConsultant);
    model.addAttribute("totalSessions", totalSessions);
    model.addAttribute("totalRevenue", totalRevenue);
    return "admin/report";
  }

  // ==================== 1. QUẢN LÝ LOẠI TƯ VẤN ====================
  @GetMapping("/category")
  public String categoryIndex(@RequestParam(value = "editId", required = false) Integer editId, Model model) {
    ConsultationCategory form = (editId != null)
        ? consultationService.getCategoryById(editId)
        : new ConsultationCategory();
    if (form == null)
      form = new ConsultationCategory();

    model.addAttribute("categoryForm", form);
    model.addAttribute("categories", consultationService.getAllCategories());
    return "admin/category";
  }

  @PostMapping("/category/save")
  public String saveCategory(@ModelAttribute("categoryForm") ConsultationCategory category, RedirectAttributes ra) {
    if (category.getName() == null || category.getName().isBlank()) {
      ra.addFlashAttribute("errorMessage", "Tên loại tư vấn không được để trống!");
      return "redirect:/admin/category";
    }
    consultationService.saveCategory(category);
    ra.addFlashAttribute("successMessage", "Lưu loại tư vấn thành công!");
    return "redirect:/admin/category";
  }

  @GetMapping("/category/delete/{id}")
  public String deleteCategory(@PathVariable("id") Integer id, RedirectAttributes ra) {
    boolean deleted = consultationService.deleteCategory(id);
    if (deleted) {
      ra.addFlashAttribute("successMessage", "Đã xóa loại tư vấn!");
    } else {
      ra.addFlashAttribute("errorMessage", "Không thể xóa loại tư vấn đang chứa gói tư vấn!");
    }
    return "redirect:/admin/category";
  }

  // ==================== 2. QUẢN LÝ GÓI TƯ VẤN ====================
  @GetMapping("/package")
  public String packageIndex(@RequestParam(value = "editId", required = false) Integer editId, Model model) {
    ConsultationPackage form = (editId != null)
        ? consultationService.getPackageById(editId)
        : new ConsultationPackage();
    if (form == null) {
      form = new ConsultationPackage();
      form.setActive(true);
    }

    model.addAttribute("packageForm", form);
    model.addAttribute("packages", consultationService.getAllPackages());
    model.addAttribute("categories", consultationService.getAllCategories());
    return "admin/package";
  }

  @PostMapping("/package/save")
  public String savePackage(@ModelAttribute("packageForm") ConsultationPackage pkg,
      @RequestParam("categoryId") Integer categoryId,
      RedirectAttributes ra) {
    ConsultationCategory cat = consultationService.getCategoryById(categoryId);
    if (cat == null) {
      ra.addFlashAttribute("errorMessage", "Vui lòng chọn loại tư vấn hợp lệ!");
      return "redirect:/admin/package";
    }
    pkg.setCategory(cat);
    if (pkg.getActive() == null) {
      pkg.setActive(false);
    }
    consultationService.savePackage(pkg);
    ra.addFlashAttribute("successMessage", "Lưu gói tư vấn thành công!");
    return "redirect:/admin/package";
  }

  @GetMapping("/package/toggle/{id}")
  public String togglePackage(@PathVariable("id") Integer id, RedirectAttributes ra) {
    consultationService.togglePackageActive(id);
    ra.addFlashAttribute("successMessage", "Đã cập nhật trạng thái gói tư vấn!");
    return "redirect:/admin/package";
  }

  @GetMapping("/package/delete/{id}")
  public String deletePackage(@PathVariable("id") Integer id, RedirectAttributes ra) {
    boolean deleted = consultationService.deletePackage(id);
    if (deleted) {
      ra.addFlashAttribute("successMessage", "Đã xóa gói tư vấn!");
    } else {
      ra.addFlashAttribute("errorMessage", "Không thể xóa gói đã có sinh viên đặt lịch! Hãy chuyển sang Tạm ngưng.");
    }
    return "redirect:/admin/package";
  }

  // ==================== 3. QUẢN LÝ & DUYỆT LỊCH ĐẶT ====================
  @GetMapping("/booking")
  public String bookingIndex(@RequestParam(value = "status", required = false) String status, Model model) {
    model.addAttribute("bookings", bookingService.getBookingsByStatus(status));
    model.addAttribute("selectedStatus", status);
    return "admin/booking";
  }

  @PostMapping("/booking/status")
  public String updateBookingStatus(@RequestParam("bookingId") Integer bookingId,
          @RequestParam("status") String status,
          RedirectAttributes ra) {
      boolean updated = bookingService.updateStatusSafely(bookingId, status);
      if (updated) {
          ra.addFlashAttribute("successMessage",
                  "Đã cập nhật lịch #BK0" + bookingId + " sang trạng thái " + status + "!");
      } else {
          ra.addFlashAttribute("errorMessage",
                  "Không thể chuyển trạng thái lịch #BK0" + bookingId + " sang " + status
                          + " (đơn đã hoàn thành/hủy hoặc bước chuyển không hợp lệ)!");
      }
      return "redirect:/admin/booking";
  }
}