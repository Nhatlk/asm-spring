package com.edu.project.unitTest.login.controller;

import com.edu.project.controller.AccountController;
import com.edu.project.dto.UserInfoDto;
import com.edu.project.entity.Account;
import com.edu.project.service.AccountService;
import com.edu.project.service.cookie.CookieService;
import com.edu.project.service.mail.MailServiceImpl;
import com.edu.project.unitTest.AccountFixture;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import static com.edu.project.unitTest.AccountFixture.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountControllerLoginTest {

  @Mock
  private AccountService accountService;

  @Mock
  private CookieService cookieService;

  @Mock
  private MailServiceImpl mailService;

  @InjectMocks
  private AccountController controller;

  private MockHttpSession session;
  private ExtendedModelMap model;
  private RedirectAttributesModelMap redirect;
  private Account student;

  @BeforeEach
  void setUp() {
    session = new MockHttpSession();
    model = new ExtendedModelMap();
    redirect = new RedirectAttributesModelMap();
    student = AccountFixture.student();
  }

  // ========== HELPER METHODS ==========

  private String login(String username,
      String password,
      boolean remember) {

    return controller.processLogin(
        username, password, remember,
        session, model, redirect);
  }

  private void givenValidStudent() {
    when(accountService.login(USERNAME, PASSWORD))
        .thenReturn(student);
  }

  private UserInfoDto currentUser() {
    return (UserInfoDto) session.getAttribute("currentUser");
  }

  // ========== TEST METHODS ==========

  // TC_LOG_01, 02, 03, 04
  @ParameterizedTest
  @CsvSource({
      "student, student, STUDENT",
      "admin, admin, ADMIN",
      "consultant1, consultant1, CONSULTANT",
      "nhatnm@fpt.edu.vn, student, STUDENT"
  })
  void shouldLoginSuccessfully(
      String loginInput,
      String username,
      String role) {

    // Arrange
    student.setUsername(username);
    student.setRole(role);

    when(accountService.login(loginInput, PASSWORD))
        .thenReturn(student);

    // Act
    String result = login(loginInput, PASSWORD, false);

    // Assert
    assertEquals("redirect:/home/index", result);

    assertNotNull(currentUser());
    assertEquals(student.getId(), currentUser().getId());
    assertEquals(username, currentUser().getUsername());
    assertEquals(role, currentUser().getRole());

    assertEquals(
        "Xin chào, " + student.getFullname() + "!",
        redirect.getFlashAttributes()
            .get("successMessage"));
  }

  // TC_LOG_05, 06, 07, 12
  @ParameterizedTest
  @CsvSource({
      "student, sai_password",
      "not_exist_user, 123456",
      "'', 123456",
      "student, ''"
  })
  void shouldRejectInvalidCredentials(
      String username, String password) {

    // Arrange
    when(accountService.login(username, password))
        .thenReturn(null);

    // Act
    String result = login(username, password, false);

    // Assert
    assertEquals("account/login", result);
    assertNull(currentUser());

    assertEquals(
        "Tên đăng nhập hoặc mật khẩu không chính xác!",
        model.get("error"));

    assertEquals(username, model.get("savedUsername"));

    verifyNoInteractions(cookieService);
  }

  // TC_LOG_08
  @Test
  void shouldRejectLockedAccount() {

    // Arrange
    Account locked = AccountFixture.lockedStudent();
    locked.setUsername("locked");

    when(accountService.login("locked", PASSWORD))
        .thenReturn(locked);

    // Act
    String result = login("locked", PASSWORD, false);

    // Assert
    assertEquals("account/login", result);
    assertNull(currentUser());

    assertEquals(
        "Tài khoản này hiện đang bị khóa (Inactive), không thể đăng nhập!",
        model.get("error"));

    verifyNoInteractions(cookieService);
  }

  // TC_LOG_09
  @Test
  void shouldSaveCookies_whenRememberMeIsEnabled() {

    // Arrange
    givenValidStudent();

    // Act
    login(USERNAME, PASSWORD, true);

    // Assert
    verify(cookieService).add("user", USERNAME, 240);
    verify(cookieService).add("pass", PASSWORD, 240);

    verify(cookieService, never()).remove(anyString());
  }

  // TC_LOG_09
  @Test
  void shouldLoadRememberedCredentials() {

    // Arrange
    when(cookieService.getValue("user"))
        .thenReturn(USERNAME);

    when(cookieService.getValue("pass"))
        .thenReturn(PASSWORD);

    // Act
    String result = controller.showLoginForm(model);

    // Assert
    assertEquals("account/login", result);
    assertEquals(USERNAME, model.get("savedUsername"));
    assertEquals(PASSWORD, model.get("savedPassword"));
  }

  // TC_LOG_10
  @Test
  void shouldRedirectToPreviousUrl_afterLogin() {

    // Arrange
    givenValidStudent();
    session.setAttribute("securityUri", "/booking/list");

    // Act
    String result = login(USERNAME, PASSWORD, false);

    // Assert
    assertEquals("redirect:/booking/list", result);
    assertNull(session.getAttribute("securityUri"));
    assertNotNull(currentUser());
  }

  // TC_LOG_11
  @Test
  void shouldRemoveCurrentUser_whenLogout() {

    // Arrange
    session.setAttribute(
        "currentUser", UserInfoDto.fromAccount(student));

    // Act
    String result = controller.logout(session);

    // Assert
    assertEquals("redirect:/auth/login", result);
    assertNull(currentUser());
  }

  // TC_LOG_13
  @Test
  void shouldRemoveCookies_whenRememberMeIsDisabled() {

    // Arrange
    givenValidStudent();

    // Act
    login(USERNAME, PASSWORD, false);

    // Assert
    verify(cookieService).remove("user");
    verify(cookieService).remove("pass");

    verify(cookieService, never())
        .add(anyString(), anyString(), anyInt());
  }
}