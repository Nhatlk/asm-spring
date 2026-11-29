package com.edu.project.service;

import com.edu.project.dto.CartItem;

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
    Collection<CartItem> getItems();
    int getTotalCount();
    BigDecimal getTotalAmount();
}