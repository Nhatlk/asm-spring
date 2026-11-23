package com.edu.project.service;
import com.edu.project.entity.Account;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AccountService {

    private final List<Account> accounts = new ArrayList<>();

    public AccountService() {
        // Khởi tạo sẵn các tài khoản mẫu theo đúng 3 vai trò của dự án
        accounts.add(new Account("admin", "123456", "Quản Trị Viên Hệ Thống", "admin@fpt.edu.vn", "ADMIN", true));
        accounts.add(new Account("consultant", "123456", "ThS. Nguyễn Văn An", "annv@fpt.edu.vn", "CONSULTANT", true));
        accounts.add(new Account("student", "123456", "Nguyễn Minh Nhật", "nhatnm@fpt.edu.vn", "STUDENT", true));
        accounts.add(new Account("locked", "123456", "Tài Khoản Bị Khóa", "locked@fpt.edu.vn", "STUDENT", false));
    }

    public Account findByUsername(String username) {
        return accounts.stream()
                .filter(a -> a.getUsername().equalsIgnoreCase(username))
                .findFirst()
                .orElse(null);
    }

    public boolean existsByUsername(String username) {
        return findByUsername(username) != null;
    }

    public void registerNewStudent(Account account) {
        account.setRole("STUDENT");
        account.setActive(true);
        accounts.add(account);
    }
}