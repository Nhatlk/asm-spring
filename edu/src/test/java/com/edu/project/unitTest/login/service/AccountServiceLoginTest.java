package com.edu.project.unitTest.login.service;

import com.edu.project.entity.Account;
import com.edu.project.repo.accountRepo.AccountRepository;
import com.edu.project.service.AccountService;
import com.edu.project.service.mail.MailService;
import com.edu.project.unitTest.AccountFixture;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.edu.project.unitTest.AccountFixture.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceLoginTest {

        @Mock
        private AccountRepository accountRepository;

        @Mock
        private MailService mailService;

        @InjectMocks
        private AccountService accountService;

        private Account student;

        @BeforeEach
        void setUp() {
                student = AccountFixture.student();
        }

        // Helper Method
        private void givenAccountExists(String loginInput) {
                when(accountRepository.findByUsernameOrEmail(
                                loginInput, loginInput))
                                .thenReturn(Optional.of(student));
        }

        // TC_LOG_01, TC_LOG_04
        @ParameterizedTest
        @ValueSource(strings = { USERNAME, EMAIL })
        void shouldReturnAccount_whenCredentialsAreCorrect(String loginInput) {

                // Arrange
                givenAccountExists(loginInput);

                // Act
                Account result = accountService.login(
                                loginInput, PASSWORD);

                // Assert
                assertSame(student, result);

                verify(accountRepository)
                                .findByUsernameOrEmail(loginInput, loginInput);
        }

        // TC_LOG_05, TC_LOG_12
        @ParameterizedTest
        @ValueSource(strings = { "sai_password", "" })
        void shouldReturnNull_whenPasswordIsInvalid(
                        String password) {

                // Arrange
                givenAccountExists(USERNAME);

                // Act
                Account result = accountService.login(
                                USERNAME, password);

                // Assert
                assertNull(result);
        }

        // TC_LOG_06, TC_LOG_07
        @ParameterizedTest
        @ValueSource(strings = { "not_exist_user", "" })
        void shouldReturnNull_whenAccountDoesNotExist(
                        String loginInput) {

                // Arrange
                when(accountRepository.findByUsernameOrEmail(
                                loginInput, loginInput))
                                .thenReturn(Optional.empty());

                // Act
                Account result = accountService.login(
                                loginInput, PASSWORD);

                // Assert
                assertNull(result);
        }
}
