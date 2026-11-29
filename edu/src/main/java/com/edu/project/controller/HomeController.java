package com.edu.project.controller;

import com.edu.project.service.BookingService;
import com.edu.project.service.ConsultationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Map;

@Controller
public class HomeController {

  private final ConsultationService consultationService;
  private final BookingService bookingService;

  public HomeController(ConsultationService consultationService, BookingService bookingService) {
    this.consultationService = consultationService;
    this.bookingService = bookingService;
  }

  @GetMapping("/")
  public String root() {
    return "redirect:/home/index";
  }

  @GetMapping("/home/index")
  public String index(Model model) {
    model.addAttribute("systemName", "CareerPath Booking Portal");
    model.addAttribute("shortDesc",
        "Nền tảng kết nối sinh viên FPT Polytechnic với đội ngũ cố vấn học tập và chuyên gia định hướng nghề nghiệp 1-1.");
    model.addAttribute("featuredPackages", consultationService.getFeaturedPackages());
    model.addAttribute("consultants", consultationService.getAllConsultants());
    model.addAttribute("totalPackages", consultationService.getAllPackages().size());
    model.addAttribute("totalBookings", bookingService.getAllBookings().size());
    return "home/index";
  }

  @GetMapping("/home/about")
  public String about(Model model) {
    model.addAttribute("aboutTitle", "Giới thiệu về CareerPath Booking Portal");
    model.addAttribute("mission",
        "Giúp sinh viên định hình rõ lộ trình nghề nghiệp, chuẩn bị CV chuẩn chỉnh và tự tin chinh phục nhà tuyển dụng.");
    return "home/about";
  }

  @GetMapping("/home/help")
  public String help(Model model) {
    model.addAttribute("aboutTitle", "Trợ giúp - CareerPath Booking Portal");
    model.addAttribute("supportEmail", "support.careerpath@fpt.edu.vn");
    return "home/help";
  }

  @GetMapping("/system/status")
  @ResponseBody
  public Map<String, Object> systemStatus() {
    return Map.of(
        "system", "CareerPath Booking Portal",
        "status", "ONLINE",
        "totalPackages", consultationService.getAllPackages().size(),
        "totalConsultants", consultationService.getAllConsultants().size(),
        "totalBookings", bookingService.getAllBookings().size());
  }
}