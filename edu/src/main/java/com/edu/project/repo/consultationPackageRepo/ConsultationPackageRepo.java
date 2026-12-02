package com.edu.project.repo.consultationPackageRepo;

import com.edu.project.entity.ConsultationPackage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ConsultationPackageRepo extends JpaRepository<ConsultationPackage, Integer> {

        // Derived Query Methods (QUERY-01)
        List<ConsultationPackage> findByActiveTrue();

        List<ConsultationPackage> findByCategory_Id(Integer categoryId);

        List<ConsultationPackage> findByCategory_IdAndIdNot(Integer categoryId, Integer excludeId);

        List<ConsultationPackage> findByNameContainingIgnoreCase(String keyword);

        List<ConsultationPackage> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice);

        // @Query JPQL nâng cao kết hợp phân trang (QUERY-02)
        @Query("""
                        SELECT p FROM ConsultationPackage p
                        WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
                        AND (:categoryId IS NULL OR p.category.id = :categoryId)
                        AND (:minPrice IS NULL OR p.price >= :minPrice)
                        AND (:maxPrice IS NULL OR p.price <= :maxPrice)
                        AND (:active IS NULL OR p.active = :active)
                        """)
        Page<ConsultationPackage> searchPackages(
                        @Param("keyword") String keyword,
                        @Param("categoryId") Integer categoryId,
                        @Param("minPrice") BigDecimal minPrice,
                        @Param("maxPrice") BigDecimal maxPrice,
                        @Param("active") Boolean active,
                        Pageable pageable);
}