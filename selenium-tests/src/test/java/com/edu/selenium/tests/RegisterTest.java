package com.edu.selenium.tests;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.edu.selenium.base.BaseTest;
import com.edu.selenium.pages.LoginPage;
import com.edu.selenium.pages.RegisterPage;

public class RegisterTest extends BaseTest {

        private static final String PASSWORD = "123456";
        private static final String FULLNAME = "Selenium Test";

        @Test(groups = { "regression" })
        public void TC_REG_11_testPasswordMismatch() {

                testInvalidRegister(
                                "TC_REG_11",
                                "confirmPassword",
                                "654321",
                                "Mật khẩu xác nhận không khớp!");
        }

        @Test(dataProvider = "validBoundaryData", groups = { "regression" })
        public void testValidBoundary(
                        String testCaseId,
                        int usernameLength,
                        int passwordLength) {

                RegisterPage page = new RegisterPage(getDriver());

                String username = randomUsername(usernameLength);
                String password = "p".repeat(passwordLength);
                String email = randomEmail();

                log.info(
                                "{} | Username length: {} | Password length: {}",
                                testCaseId,
                                username.length(),
                                password.length());

                log.info("Test account: {}", username);

                page.open();

                page.register(
                                username,
                                FULLNAME,
                                email,
                                password,
                                password);

                Assert.assertEquals(
                                page.getSuccessMessage(),
                                "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");

                Assert.assertEquals(
                                page.getCurrentPath(),
                                "/auth/login");

                LoginPage loginPage = new LoginPage(getDriver());

                loginPage.login(username, password);

                Assert.assertTrue(
                                loginPage.isLoggedIn(),
                                "Tài khoản vừa đăng ký không thể login");

                Assert.assertEquals(
                                loginPage.getUserRole(),
                                "STUDENT");
        }

        @DataProvider(name = "validBoundaryData")
        public Object[][] validBoundaryData() {

                return new Object[][] {

                                { "TC_REG_13", 3, 6 },
                                { "TC_REG_14", 4, 6 },
                                { "TC_REG_15", 49, 6 },
                                { "TC_REG_16", 50, 6 },

                                { "TC_REG_19", 16, 3 },
                                { "TC_REG_20", 16, 255 }
                };
        }

        private String randomUsername(int length) {

                String characters = "abcdefghijklmnopqrstuvwxyz0123456789";

                StringBuilder username = new StringBuilder();

                for (int i = 0; i < length; i++) {

                        int index = ThreadLocalRandom.current()
                                        .nextInt(characters.length());

                        username.append(characters.charAt(index));
                }

                return username.toString();
        }

        @Test(groups = { "regression" })
        public void TC_REG_12_testKeepFormData() {

                RegisterPage page = new RegisterPage(getDriver());

                String username = randomUsername();
                String fullname = "Selenium Test";

                page.open();

                page.register(
                                username,
                                fullname,
                                "invalid_email",
                                PASSWORD,
                                PASSWORD);

                Assert.assertTrue(
                                page.getFieldError("email")
                                                .contains("Định dạng Email không hợp lệ"));

                Assert.assertEquals(
                                page.getFieldValue("username"),
                                username,
                                "Username không được giữ lại");

                Assert.assertEquals(
                                page.getFieldValue("fullname"),
                                fullname,
                                "Fullname không được giữ lại");

                Assert.assertEquals(
                                page.getCurrentPath(),
                                "/account/sign-up");
        }

        // ==============================
        // DYNAMIC TEST DATA
        // ==============================

        private String randomUsername() {

                return "auto_" + UUID.randomUUID()
                                .toString()
                                .replace("-", "")
                                .substring(0, 12);
        }

        private String randomEmail() {

                return randomUsername() + "@example.test";
        }

        // ==============================
        // REGISTER SUCCESS
        // ==============================

        @Test(groups = { "smoke", "regression" })
        public void TC_REG_01_testRegisterSuccess() {

                RegisterPage page = new RegisterPage(getDriver());

                String username = randomUsername();
                String email = randomEmail();

                log.info("Tạo tài khoản test: {}", username);

                page.open();

                page.register(
                                username,
                                FULLNAME,
                                email,
                                PASSWORD,
                                PASSWORD);

                Assert.assertEquals(
                                page.getSuccessMessage(),
                                "Đăng ký tài khoản thành công! Vui lòng đăng nhập.");

                Assert.assertEquals(
                                page.getCurrentPath(),
                                "/auth/login");

                // Kiểm tra tài khoản vừa tạo có thể login
                LoginPage loginPage = new LoginPage(getDriver());

                loginPage.login(username, PASSWORD);

                Assert.assertEquals(
                                loginPage.getUserRole(), "STUDENT");

                Assert.assertTrue(
                                loginPage.isLoggedIn(),
                                "Tài khoản vừa đăng ký không thể đăng nhập");
        }

        // ==============================
        // DUPLICATE USERNAME
        // ==============================

        @Test(groups = { "regression" })
        public void TC_REG_06_testDuplicateUsername() {

                RegisterPage page = new RegisterPage(getDriver());

                page.open();

                page.register(
                                "student",
                                FULLNAME,
                                randomEmail(),
                                PASSWORD,
                                PASSWORD);

                Assert.assertTrue(
                                page.getFieldError("username")
                                                .contains("Tên đăng nhập này đã tồn tại!"));

                Assert.assertEquals(
                                page.getCurrentPath(),
                                "/account/sign-up");
        }

        // ==============================
        // VALIDATION DATA PROVIDER
        // ==============================

        @DataProvider(name = "invalidRegisterData")
        public Object[][] invalidRegisterData() {

                return new Object[][] {

                                {
                                                "TC_REG_03", "username", "",
                                                "Tên đăng nhập không được để trống"
                                },
                                {
                                                "TC_REG_04", "username", "ab",
                                                "Tên đăng nhập phải từ 3 đến 50 ký tự"
                                },
                                {
                                                "TC_REG_05", "username", "a".repeat(51),
                                                "Tên đăng nhập phải từ 3 đến 50 ký tự"
                                },
                                {
                                                "TC_REG_07", "fullname", "   ",
                                                "Họ và tên không được để trống"
                                },
                                {
                                                "TC_REG_08", "email", "invalid-email",
                                                "Định dạng Email không hợp lệ"
                                },
                                {
                                                "TC_REG_09", "email", "nhatnm@fpt.edu.vn",
                                                "Email này đã được sử dụng!"
                                },
                                {
                                                "TC_REG_10", "password", "12",
                                                "Mật khẩu phải từ 3 ký tự trở lên"
                                },

                                {
                                                "TC_REG_17", "email", "",
                                                "Email không được để trống"
                                },
                                {
                                                "TC_REG_18", "password", "",
                                                "Mật khẩu không được để trống"
                                },
                                {
                                                "TC_REG_21", "password", "p".repeat(256),
                                                "Mật khẩu phải từ 3 ký tự trở lên"
                                }

                };
        }

        @Test(dataProvider = "invalidRegisterData", groups = { "regression" })
        public void testInvalidRegister(
                        String testCaseId,
                        String field,
                        String invalidValue,
                        String expectedError) {

                RegisterPage page = new RegisterPage(getDriver());

                // Dữ liệu mặc định hợp lệ
                String username = randomUsername();
                String fullname = FULLNAME;
                String email = randomEmail();
                String password = PASSWORD;
                String confirmPassword = PASSWORD;

                // Chỉ thay đổi Field cần kiểm thử
                switch (field) {

                        case "username" -> username = invalidValue;

                        case "fullname" -> fullname = invalidValue;

                        case "email" -> email = invalidValue;

                        case "password" -> {
                                password = invalidValue;
                                confirmPassword = invalidValue;
                        }

                        case "confirmPassword" ->
                                confirmPassword = invalidValue;

                        default -> throw new IllegalArgumentException(
                                        "Field không hợp lệ: " + field);
                }

                log.info("Kiểm thử {} - Field: {}", testCaseId, field);

                page.open();

                page.register(
                                username,
                                fullname,
                                email,
                                password,
                                confirmPassword);

                String actualError = page.getFieldError(field);

                Assert.assertTrue(
                                actualError.contains(expectedError),
                                testCaseId
                                                + " | Expected: " + expectedError
                                                + " | Actual: " + actualError);

                Assert.assertEquals(
                                page.getCurrentPath(),
                                "/account/sign-up");
        }
}