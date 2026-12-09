package com.edu.project.service.cart;

import com.edu.project.dto.CartItemDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;

public interface CartService {
    void add(Integer packageId);
    void remove(Integer packageId);
    void update(Integer packageId, int quantity);
    void updateSchedule(Integer packageId, Integer consultantId, String consultantName,
                        LocalDate preferredDate, String preferredTime);
    void clear();
    Collection<CartItemDto> getItems();
    int getTotalCount();
    BigDecimal getTotalAmount();
    // Gộp giỏ hàng tạm (RAM) của Guest vào DB khi vừa đăng nhập
    void mergeGuestCartToDb(Integer accountId);
}