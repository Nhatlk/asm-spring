package com.edu.project.service;

import com.edu.project.dto.CartItem;
import com.edu.project.entity.ConsultationPackage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

@Service("cartService")
@SessionScope // Mỗi phiên trình duyệt có một giỏ đặt lịch độc lập không như @bean bình thường 
// khi app start thì nó nạp ngay mà khi có người dùng thì nó sẽ tạo ra 1 instance duy nhất cho tất cả người dùng
public class CartServiceImpl implements CartService {

    @Autowired
    private ConsultationService consultationService;

    private final Map<Integer, CartItem> items = new LinkedHashMap<>();

    @Override
    public void add(Integer packageId) {
        CartItem existing = items.get(packageId);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + 1);
        } else {
            ConsultationPackage pkg = consultationService.getPackageById(packageId);
            if (pkg != null) {
                CartItem newItem = CartItem.builder()
                        .packageId(pkg.getId())
                        .packageName(pkg.getName())
                        .price(pkg.getPrice())
                        .duration(pkg.getDuration())
                        .quantity(1)
                        .build();
                items.put(packageId, newItem);
            }
        }
    }

    @Override
    public void remove(Integer packageId) {
        items.remove(packageId);
    }

    @Override
    public void update(Integer packageId, int quantity) {
        CartItem item = items.get(packageId);
        if (item != null) {
            if (quantity <= 0) {
                items.remove(packageId);
            } else {
                item.setQuantity(quantity);
            }
        }
    }

    @Override
    public void updateSchedule(Integer packageId, Integer consultantId, String consultantName,
                            LocalDate preferredDate, String preferredTime) {
        CartItem item = items.get(packageId);
        if (item != null) {
            item.setConsultantId(consultantId);
            item.setConsultantName(consultantName);
            item.setPreferredDate(preferredDate);
            item.setPreferredTime(preferredTime);
        }
    }

    @Override
    public void clear() {
        items.clear();
    }

    @Override
    public Collection<CartItem> getItems() {
        return items.values();
    }

    @Override
    public int getTotalCount() {
        return items.values().stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    @Override
    public BigDecimal getTotalAmount() {
        return items.values().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}