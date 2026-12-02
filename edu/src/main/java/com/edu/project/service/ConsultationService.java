package com.edu.project.service;

import com.edu.project.entity.Consultant;
import com.edu.project.entity.ConsultationCategory;
import com.edu.project.entity.ConsultationPackage;
import com.edu.project.repo.consultationRepo.*;
import com.edu.project.repo.consultationCategoryRepo.*;
import com.edu.project.repo.consultationPackageRepo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ConsultationService {

        @Autowired
        private ConsultationCategoryRepository categoryRepository;

        @Autowired
        private ConsultantRepo consultantRepository;

        @Autowired
        private ConsultationPackageRepo packageRepository;

        // --- ADMIN CRUD: LOẠI TƯ VẤN ---
        public ConsultationCategory getCategoryById(Integer id) {
                return categoryRepository.findById(id).orElse(null);
        }

        public ConsultationCategory saveCategory(ConsultationCategory category) {
                return categoryRepository.save(category);
        }

        public boolean deleteCategory(Integer id) {
                // Không xóa nếu danh mục đang chứa gói tư vấn (tránh lỗi khóa ngoại)
                if (!packageRepository.findByCategory_Id(id).isEmpty()) {
                        return false;
                }
                categoryRepository.deleteById(id);
                return true;
        }

        // --- ADMIN CRUD: GÓI TƯ VẤN ---
        public ConsultationPackage savePackage(ConsultationPackage pkg) {
                return packageRepository.save(pkg);
        }

        public void togglePackageActive(Integer id) {
                ConsultationPackage pkg = packageRepository.findById(id).orElse(null);
                if (pkg != null) {
                        pkg.setActive(!Boolean.TRUE.equals(pkg.getActive()));
                        packageRepository.save(pkg);
                }
        }

        public boolean deletePackage(Integer id) {
                try {
                        packageRepository.deleteById(id);
                        return true;
                } catch (Exception e) {
                        // Đã có BookingDetail tham chiếu -> không xóa cứng được
                        return false;
                }
        }





// ====================================================================================================================



        public List<ConsultationCategory> getAllCategories() {
                return categoryRepository.findAll();
        }

        public List<Consultant> getAllConsultants() {
                return consultantRepository.findByActiveTrue();
        }

        public Consultant getConsultantById(Integer id) {
                return consultantRepository.findById(id).orElse(null);
        }

        public List<ConsultationPackage> getAllPackages() {
                return packageRepository.findAll();
        }

        public List<ConsultationPackage> getFeaturedPackages() {
                return packageRepository.findByActiveTrue().stream().limit(4).toList();
        }

        public ConsultationPackage getPackageById(Integer id) {
                return packageRepository.findById(id).orElse(null);
        }

        public List<ConsultationPackage> getRelatedPackages(Integer categoryId, Integer excludeId) {
                return packageRepository.findByCategory_IdAndIdNot(categoryId, excludeId);
        }

        public List<ConsultationPackage> getPackagesByCategory(Integer categoryId) {
                return packageRepository.findByCategory_Id(categoryId);
        }

        public List<ConsultationPackage> searchByKeyword(String keyword) {
                if (keyword == null || keyword.isBlank()) {
                        return packageRepository.findAll();
                }
                return packageRepository.findByNameContainingIgnoreCase(keyword.trim());
        }

        public List<ConsultationPackage> searchByPriceRange(BigDecimal min, BigDecimal max) {
                return packageRepository.searchPackages(null, null, min, max, null, Pageable.unpaged()).getContent();
        }

        // Phục vụ tìm kiếm kết hợp phân trang + sắp xếp (Lab 6–7 & QUERY-02)
        public Page<ConsultationPackage> searchPackages(String keyword, Integer categoryId,
                        BigDecimal minPrice, BigDecimal maxPrice,
                        Boolean active, Pageable pageable) {
                return packageRepository.searchPackages(keyword, categoryId, minPrice, maxPrice, active, pageable);
        }
}