package com.edu.project.service;

import com.edu.project.config.PasswordConfig;
import com.edu.project.entity.Account;
import com.edu.project.repo.accountRepo.AccountRepository;
import com.edu.project.service.mail.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private MailService mailService;

    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    public Account findById(Integer id) {
        return accountRepository.findById(id).orElse(null);
    }

    public Account findByEmail(String username) {
        return accountRepository.findByEmail(username).orElse(null);
    }

    public boolean existsByUsername(String username) {
        return accountRepository.existsByUsername(username);
    }

    public boolean existsByEmail(String email) {
        return accountRepository.existsByEmail(email);
    }

    public Account login(String loginInput, String password) {
    Account acc = accountRepository.findByUsernameOrEmail(loginInput, loginInput).orElse(null);
    
    if(acc == null || password == null || password.isEmpty()) {
        return null;
    }

    var passDB = acc.getPassword();
    if(passDB.startsWith("$2a$") || passDB.startsWith("$2b$")){
        return passwordEncoder.matches(password, passDB) ? acc : null;
    }

    // nân pass cũ
    if(passDB.equals(password)) {
        acc.setPassword(passwordEncoder.encode(password));
        accountRepository.save(acc);
        return acc;
    }
    return null;
}

    public Account registerNewStudent(Account account) {
        account.setRole("STUDENT");
        account.setActive(true);
        account.setPassword(passwordEncoder.encode(account.getPassword()));
        Account saved = accountRepository.save(account);
        mailService.sendWelcomeAccount(saved);
        return saved;
    }

    public Account save(Account account) {
        return accountRepository.save(account);
    }
}