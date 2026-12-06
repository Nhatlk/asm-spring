package com.edu.selenium.tests;

import java.time.Duration;
import java.time.Instant;

import org.openqa.selenium.Cookie;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.edu.selenium.base.BaseTest;
import com.edu.selenium.pages.LoginPage;

public class LoginTest extends BaseTest {

        private static final String PASSWORD = "123456";

        private static final String INVALID_LOGIN = "Tên đăng nhập hoặc mật khẩu không chính xác!";

        private static final String LOCKED_ACCOUNT = "Tài khoản này hiện đang bị khóa (Inactive), không thể đăng nhập!";

        @Test(groups = { "regression" })
        public void TC_LOG_13_testDisableRememberMe() {

                LoginPage page = new LoginPage(getDriver());

                // Arrange: Tạo Cookie ghi nhớ trước
                page.open();
                page.setRememberMe(true);
                page.login("student", PASSWORD);

                System.out.println("PATH: " + page.getCurrentPath());
                System.out.println("Logged in: " + page.isLoggedIn());

                Assert.assertTrue(page.isLoggedIn());

                Assert.assertNotNull(
                                getDriver().manage().getCookieNamed("user"));

                Assert.assertNotNull(
                                getDriver().manage().getCookieNamed("pass"));

                page.logout();
                page.open();

                // Act: Đăng nhập lại nhưng tắt Remember Me
                page.setRememberMe(false);
                page.login("student", PASSWORD);

                Assert.assertTrue(page.isLoggedIn());

                // Assert: Cookie cũ phải bị xóa
                Assert.assertNull(
                                getDriver().manage().getCookieNamed("user"));

                Assert.assertNull(
                                getDriver().manage().getCookieNamed("pass"));

                page.logout();
                page.open();

                Assert.assertEquals(
                                page.getUsernameValue(), "");

                Assert.assertTrue(
                                page.getPasswordValue().isEmpty());

                Assert.assertFalse(
                                page.isRememberMeSelected());
        }

        @Test(groups = { "regression" })
        public void TC_LOG_10_testRedirectAfterLogin() {

                LoginPage page = new LoginPage(getDriver());

                // Guest truy cập trang cần đăng nhập
                page.openBookingList();

                Assert.assertEquals(
                                page.getCurrentPath(), "/auth/login");

                // Đăng nhập ngay tại trang được redirect đến
                page.login("student", PASSWORD);

                System.out.println("PATH: " + page.getCurrentPath());
                System.out.println("Logged in: " + page.isLoggedIn());

                Assert.assertTrue(page.isLoggedIn());

                Assert.assertEquals(
                                page.getCurrentPath(), "/booking/list",
                                "Không quay về URL ban đầu");
        }

        @Test(groups = { "regression" })
        public void TC_LOG_09_testRememberMe() {

                LoginPage page = new LoginPage(getDriver());

                page.open();
                page.setRememberMe(true);
                page.login("student", PASSWORD);

                System.out.println("PATH: " + page.getCurrentPath());
                System.out.println("Logged in: " + page.isLoggedIn());

                Assert.assertTrue(page.isLoggedIn());

                Cookie userCookie = getDriver()
                                .manage().getCookieNamed("user");

                Cookie passCookie = getDriver()
                                .manage().getCookieNamed("pass");

                Assert.assertNotNull(userCookie);
                Assert.assertNotNull(passCookie);

                assertCookieExpiry(userCookie);
                assertCookieExpiry(passCookie);

                page.logout();
                page.open();

                Assert.assertEquals(
                                page.getUsernameValue(), "student");

                Assert.assertTrue(
                                PASSWORD.equals(page.getPasswordValue()),
                                "Mật khẩu ghi nhớ không chính xác");

                Assert.assertTrue(page.isRememberMeSelected());
        }

        private void assertCookieExpiry(Cookie cookie) {

                Assert.assertNotNull(cookie.getExpiry());

                long remainingHours = Duration.between(
                                Instant.now(),
                                cookie.getExpiry().toInstant()).toHours();

                Assert.assertTrue(
                                remainingHours >= 239 && remainingHours <= 240,
                                "Thời hạn Cookie không chính xác");
        }

        // ==============================
        // DATA PROVIDER
        // ==============================

        @DataProvider(name = "validLoginData")
        public Object[][] validLoginData() {

                return new Object[][] {
                                { "TC_LOG_01", "student", PASSWORD, "STUDENT" },
                                { "TC_LOG_02", "admin", PASSWORD, "ADMIN" },
                                { "TC_LOG_04", "admin@fpt.edu.vn", PASSWORD, "ADMIN" }
                };
        }

        @DataProvider(name = "invalidLoginData")
        public Object[][] invalidLoginData() {

                return new Object[][] {
                                { "TC_LOG_05", "student", "wrong123", INVALID_LOGIN },
                                { "TC_LOG_06", "unknown_user_999", PASSWORD, INVALID_LOGIN },
                                { "TC_LOG_08", "locked", PASSWORD, LOCKED_ACCOUNT }
                };
        }

        // ==============================
        // LOGIN SUCCESS
        // ==============================

        @Test(dataProvider = "validLoginData", groups = { "smoke", "regression" })
        public void testValidLogin(
                        String testCaseId,
                        String username,
                        String password,
                        String expectedRole) {

                // Arrange
                LoginPage page = new LoginPage(getDriver());

                page.open();

                // Act
                page.login(username, password);

                // Assert
                Assert.assertEquals(
                                page.getUserRole(),
                                expectedRole,
                                testCaseId + ": Role không chính xác");

                Assert.assertTrue(
                                page.isLoggedIn(),
                                testCaseId + ": Đăng nhập thất bại");

                Assert.assertEquals(
                                page.getCurrentPath(),
                                "/home/index",
                                testCaseId + ": Redirect không chính xác");
        }

        // ==============================
        // LOGIN FAILURE
        // ==============================

        @Test(dataProvider = "invalidLoginData", groups = { "regression" })
        public void testInvalidLogin(
                        String testCaseId,
                        String username,
                        String password,
                        String expectedError) {

                LoginPage page = new LoginPage(getDriver());

                page.open();

                page.login(username, password);

                Assert.assertEquals(
                                page.getErrorMessage(),
                                expectedError,
                                testCaseId + ": Thông báo lỗi không chính xác");

                Assert.assertFalse(
                                page.isLoggedIn(),
                                testCaseId + ": Không được phép đăng nhập");

                Assert.assertEquals(
                                page.getCurrentPath(),
                                "/auth/login");
        }

        // ==============================
        // LOGOUT
        // ==============================

        @Test(groups = { "smoke", "regression" })
        public void TC_LOG_11_testLogout() {

                LoginPage page = new LoginPage(getDriver());

                page.open();

                page.login("student", PASSWORD);

                Assert.assertEquals(page.getUserRole(), "STUDENT");

                page.logout();

                Assert.assertEquals(
                                page.getCurrentPath(),
                                "/auth/login");

                Assert.assertFalse(
                                page.isLoggedIn(),
                                "Người dùng vẫn đang đăng nhập");
        }

        // ================

        @Test(groups = { "regression" })
        public void TC_LOG_03_testConsultantLogin() {

                LoginPage page = new LoginPage(getDriver());

                page.open();
                page.login("consultant1", PASSWORD);

                Assert.assertEquals(
                                page.getUserRole(), "CONSULTANT");

                Assert.assertTrue(page.isLoggedIn());

                Assert.assertEquals(
                                page.getCurrentPath(), "/home/index");

                Assert.assertTrue(
                                page.isConsultantMenuDisplayed());
        }

        @DataProvider(name = "emptyLoginData")
        public Object[][] emptyLoginData() {

                return new Object[][] {
                                { "TC_LOG_07", "", PASSWORD },
                                { "TC_LOG_12", "student", "" }
                };
        }

        @Test(dataProvider = "emptyLoginData", groups = { "regression" })
        public void testEmptyLogin(
                        String testCaseId,
                        String username,
                        String password) {

                LoginPage page = new LoginPage(getDriver());

                page.open();
                page.login(username, password);

                String validationMessage = username.isEmpty()
                                ? page.getUsernameValidationMessage()
                                : page.getPasswordValidationMessage();

                Assert.assertFalse(
                                validationMessage.isBlank(),
                                testCaseId + ": Validation phải hiển thị");

                Assert.assertEquals(
                                page.getCurrentPath(), "/auth/login");

                Assert.assertFalse(page.isLoggedIn());

                // Kiểm tra vẫn không truy cập được trang bảo vệ
                page.openBookingList();

                Assert.assertEquals(
                                page.getCurrentPath(), "/auth/login");
        }
}