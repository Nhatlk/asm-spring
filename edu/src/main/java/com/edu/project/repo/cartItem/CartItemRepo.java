package com.edu.project.repo.cartItem;

import com.edu.project.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface CartItemRepo extends JpaRepository<CartItem, Integer> {

    List<CartItem> findByAccountIdOrderByIdAsc(Integer accountId);

    Optional<CartItem> findByAccountIdAndConsultationPackageId(Integer accountId, Integer packageId);

    @Transactional
    void deleteByAccountIdAndConsultationPackageId(Integer accountId, Integer packageId);

    @Transactional
    void deleteByAccountId(Integer accountId);
}