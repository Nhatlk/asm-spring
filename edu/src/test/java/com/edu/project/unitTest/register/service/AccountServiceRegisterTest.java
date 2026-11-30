package com.edu.project.unitTest.register.service;


import com.edu.project.entity.Account;
import com.edu.project.repo.accountRepo.AccountRepository;
import com.edu.project.service.AccountService;
import com.edu.project.service.mail.MailService;
import com.edu.project.unitTest.AccountFixture;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceRegisterTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private MailService mailService;

    @InjectMocks
    private AccountService accountService;

    // TC_REG_01, TC_REG_22
    @ParameterizedTest
    @CsvSource({
        "TC_REG_01, STUDENT, true",
        "TC_REG_22, ADMIN, false"
    })
    void shouldRegisterAccountAsStudent(
            String testCaseId,
            String role,
            boolean active) {

        // Arrange
        Account account = AccountFixture.newStudent();

        account.setRole(role);
        account.setActive(active);

        when(accountRepository.save(account))
                .thenReturn(account);

        // Act
        Account result =
                accountService.registerNewStudent(account);

        // Assert
        assertNotNull(result);
        assertEquals("STUDENT", result.getRole());
        assertTrue(result.getActive());

        verify(accountRepository).save(account);
        verify(mailService).sendWelcomeAccount(result);
    }
}