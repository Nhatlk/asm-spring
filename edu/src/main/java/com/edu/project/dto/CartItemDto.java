package com.edu.project.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDto implements Serializable {
    private Integer packageId;
    private String packageName;
    private BigDecimal price;
    private Integer duration; // Khớp tên thuộc tính duration của ConsultationPackage
    private int quantity;     // Số lượng buổi tư vấn đặt
    // private Integer durationMinutes;

    // Thông tin lịch hẹn tùy chọn cho từng mục trong giỏ (CART-01)
    private Integer consultantId;
    private String consultantName;
    private LocalDate preferredDate;
    private String preferredTime;

    public BigDecimal getSubtotal() {
        if (price == null) return BigDecimal.ZERO;
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}