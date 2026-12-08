package com.edu.project.repo;

/**
 * PersistentLoginRepo
 */
import com.edu.project.entity.PersistentLogin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface PersistentLoginRepo extends JpaRepository<PersistentLogin, String> {

    // Dùng khi phát hiện bị hack: đá văng TOÀN BỘ thiết bị của tài khoản này
    @Transactional
    void deleteByAccountId(Integer accountId);
}