package com.edu.project.unitTest.register.controller;


import com.edu.project.controller.AccountController;
import com.edu.project.entity.Account;
import com.edu.project.service.AccountService;
import com.edu.project.service.cookie.CookieService;
import com.edu.project.service.mail.MailServiceImpl;
import com.edu.project.unitTest.AccountFixture;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.beanvalidation.SpringValidatorAdapter;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountControllerRegisterTest {

    @Mock
    private AccountService accountService;

    @Mock
    private CookieService cookieService;

    @Mock
    private MailServiceImpl mailService;

    @InjectMocks
    private AccountController controller;

    private static ValidatorFactory validatorFactory;

    private Account account;
    private BeanPropertyBindingResult errors;
    private ExtendedModelMap model;
    private RedirectAttributesModelMap redirect;

    @BeforeAll
    static void initValidator() {
        validatorFactory =
                Validation.buildDefaultValidatorFactory();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @BeforeEach
    void setUp() {
        account = AccountFixture.newStudent();

        errors = new BeanPropertyBindingResult(
                account, "account");

        model = new ExtendedModelMap();
        redirect = new RedirectAttributesModelMap();
    }

    // ========== HELPER METHODS ==========

    private String register(String confirmPassword) {

        SpringValidatorAdapter validator =
                new SpringValidatorAdapter(
                        validatorFactory.getValidator());

        validator.validate(account, errors);

        return controller.processSignUp(
                account,
                errors,
                confirmPassword,
                model,
                redirect
        );
    }

    private void assertRejected(String result) {

        assertEquals("account/sign-up", result);

        verify(accountService, never())
                .registerNewStudent(any());

        verifyNoInteractions(mailService);
    }

    private void assertSuccessful(String result) {

        assertEquals("redirect:/auth/login", result);
        assertFalse(errors.hasErrors());

        verify(accountService)
                .registerNewStudent(account);

        assertEquals(
                "Đăng ký tài khoản thành công! Vui lòng đăng nhập.",
                redirect.getFlashAttributes()
                        .get("successMessage")
        );
    }

    private void setField(String field, String value) {
        switch (field) {
            case "username" -> account.setUsername(value);
            case "password" -> account.setPassword(value);
            case "email" -> account.setEmail(value);
            case "fullname" -> account.setFullname(value);
            default -> throw new IllegalArgumentException(field);
        }
    }

    // ========== TEST METHODS ==========

    // TC_REG_01
    @Test
    void shouldRegisterSuccessfully() {

        String result = register(account.getPassword());

        assertSuccessful(result);
    }

    // TC_REG_06, TC_REG_09
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "TC_REG_06, username, Tên đăng nhập này đã tồn tại!",
        "TC_REG_09, email, Email này đã được sử dụng!"
    })
    void shouldRejectDuplicateAccount(
            String testCaseId,
            String field,
            String expectedMessage) {

        // Arrange
        if (field.equals("username")) {
            when(accountService.existsByUsername(
                    account.getUsername()))
                    .thenReturn(true);
        } else {
            when(accountService.existsByEmail(
                    account.getEmail()))
                    .thenReturn(true);
        }

        // Act
        String result = register(account.getPassword());

        // Assert
        assertRejected(result);

        assertNotNull(errors.getFieldError(field));

        assertEquals(expectedMessage,
                errors.getFieldError(field)
                        .getDefaultMessage());
    }

    // TC_REG_11
    @Test
    void shouldRejectPasswordMismatch() {

        String result = register("654321");

        assertRejected(result);

        assertEquals(
                "Mật khẩu xác nhận không khớp!",
                model.get("confirmError")
        );
    }

    // Equivalence Partitioning
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "TC_REG_03, username, '', NotBlank",
        "TC_REG_07, fullname, '   ', NotBlank",
        "TC_REG_08, email, invalid_email, Email",
        "TC_REG_17, email, '', NotBlank",
        "TC_REG_18, password, '', NotBlank"
    })
    void shouldRejectInvalidInput(
            String testCaseId,
            String field,
            String value,
            String expectedCode) {

        // Arrange
        setField(field, value);

        // Act
        String result = register(account.getPassword());

        // Assert
        assertRejected(result);

        assertTrue(errors.getFieldErrors(field)
                .stream()
                .anyMatch(error ->
                        expectedCode.equals(error.getCode())));
    }

    // Boundary Value Analysis - Invalid
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "TC_REG_04, username, 2",
        "TC_REG_05, username, 51",
        "TC_REG_10, password, 2",
        "TC_REG_21, password, 256"
    })
    void shouldRejectInvalidLength(
            String testCaseId,
            String field,
            int length) {

        // Arrange
        setField(field, "a".repeat(length));

        // Act
        String result = register(account.getPassword());

        // Assert
        assertRejected(result);

        assertTrue(errors.getFieldErrors(field)
                .stream()
                .anyMatch(error ->
                        "Size".equals(error.getCode())));
    }

    // Boundary Value Analysis - Valid
    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "TC_REG_13, username, 3",
        "TC_REG_14, username, 4",
        "TC_REG_15, username, 49",
        "TC_REG_16, username, 50",
        "TC_REG_19, password, 3",
        "TC_REG_20, password, 255"
    })
    void shouldAcceptValidLength(
            String testCaseId,
            String field,
            int length) {

        // Arrange
        setField(field, "a".repeat(length));

        // Act
        String result = register(account.getPassword());

        // Assert
        assertSuccessful(result);
    }
}