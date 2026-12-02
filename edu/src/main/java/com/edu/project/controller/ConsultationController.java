package com.edu.project.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.edu.project.entity.ConsultationCategory;
import com.edu.project.entity.ConsultationPackage;
import com.edu.project.service.ConsultationService;

@Controller
@RequestMapping("/consultation")
public class ConsultationController {

  private final ConsultationService consultationService;

  

  public ConsultationController(ConsultationService cs) {
    this.consultationService = cs;
  }

  @ModelAttribute("categories")
  public List<ConsultationCategory> populateCategories() {
    return consultationService.getAllCategories();
  }

  // Trang danh sách hợp nhất: Tìm kiếm + Lọc danh mục + Lọc giá + Sắp xếp + Phân
  // trang
  @GetMapping("/list")
  public String list(@RequestParam(value = "keyword", required = false) String keyword,
      @RequestParam(value = "categoryId", required = false) Integer categoryId,
      @RequestParam(value = "min", required = false) BigDecimal min,
      @RequestParam(value = "max", required = false) BigDecimal max,
      @RequestParam(value = "sort", defaultValue = "id_asc") String sort,
      @RequestParam(value = "page", defaultValue = "0") int page,
      Model model) {

    // 1. Xác định tiêu chí sắp xếp (Sort)
    Sort sortObj = switch (sort) {
      case "price_asc" -> Sort.by(Sort.Direction.ASC, "price");
      case "price_desc" -> Sort.by(Sort.Direction.DESC, "price");
      case "duration_asc" -> Sort.by(Sort.Direction.ASC, "duration");
      default -> Sort.by(Sort.Direction.ASC, "id");
      // default -> Sort.by(Direction.ASC, "id");
      //default -> Sort.by(Sort.Direction.ASC, "id", "name" , "price");
    };

    // 2. Tạo Pageable (4 gói/trang, đảm bảo page không bị âm)
    int currentPage = Math.max(0, page);
    Pageable pageable = PageRequest.of(currentPage, 4, sortObj);

    // 3. Truy vấn SQL Server qua Repository (active = null để hiện tất cả gói)
    String cleanKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
    Page<ConsultationPackage> pageData = consultationService.searchPackages(
        cleanKeyword, categoryId, min, max, null, pageable);
    
    // Page đúng nghĩa là 1 trang (Page)
    // pageData.getsize
    // pageData.getTotalPage
    // pageData.getNumber
    // pageData.getTotalElement

    // 4. Đẩy dữ liệu và trạng thái bộ lọc sang View để giữ nguyên khi chuyển trang
    model.addAttribute("pageData", pageData);
    model.addAttribute("packages", pageData.getContent()); // 
    model.addAttribute("keyword", keyword);
    model.addAttribute("selectedCategoryId", categoryId);
    model.addAttribute("min", min);
    model.addAttribute("max", max);
    model.addAttribute("sort", sort);

    return "consultation/list";
  }

  // Lọc theo loại tư vấn (MVC-03 & WEB-01)
  @GetMapping("/category/{id}")
  public String filterByCategory(@PathVariable("id") Integer id) {
      return "redirect:/consultation/list?categoryId=" + id;
  }

  // Xem chi tiết 1 gói tư vấn
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable("id") Integer id, Model model) {
        ConsultationPackage pkg = consultationService.getPackageById(id);
        if (pkg == null) {
            return "redirect:/consultation/list";
        }
        model.addAttribute("pkg", pkg);
        model.addAttribute("relatedPackages",
                consultationService.getRelatedPackages(pkg.getCategory().getId(), pkg.getId()));
        return "consultation/detail";
    }

  @GetMapping("/search")
  public String search(@RequestParam(value = "keyword", defaultValue = "") String keyword) {
      return "redirect:/consultation/list?keyword=" + keyword;
  }

  @GetMapping("/search-price")
  public String searchByPrice(@RequestParam("min") Optional<BigDecimal> min,
                              @RequestParam("max") Optional<BigDecimal> max) {
      StringBuilder url = new StringBuilder("redirect:/consultation/list?");
      min.ifPresent(v -> url.append("min=").append(v).append("&"));
      max.ifPresent(v -> url.append("max=").append(v));
      return url.toString();
  }
}