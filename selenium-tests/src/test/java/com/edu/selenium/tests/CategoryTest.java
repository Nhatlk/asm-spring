package com.edu.selenium.tests;

import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;

import com.edu.selenium.base.BaseTest;
import com.edu.selenium.base.BrowserDriverFactory;
import com.edu.selenium.pages.LoginPage;
import com.edu.selenium.pages.CategoryPage;
import com.edu.selenium.pages.CategoryPage.CategoryRow;

public class CategoryTest extends BaseTest {

        private static final String ADMIN = "admin";
        private static final String PASSWORD = "123456";

        // ==========================================
        // HELPER METHODS
        // ==========================================
        private void assertDuplicateRejected(
                        CategoryPage page,
                        List<CategoryRow> before) {

                Assert.assertTrue(
                                page.isCategoryPageDisplayed(),
                                "Hệ thống không còn hiển thị trang Category");

                String error = page.getVisibleErrorMessage();

                String success = page.getVisibleSuccessMessage();

                log.info("[DUPLICATE ERROR] {}", error);

                log.info("[SUCCESS MESSAGE] {}", success);

                log.info(
                                "[ROW COUNT] Before: {} | After: {}",
                                before.size(),
                                page.getCategoryCount());

                // Không được tạo thêm hoặc sửa dữ liệu
                assertSnapshot(page, before);

                // Kiểm tra phản hồi validation
                assertValidationRejected(page);

                String message = (error + " " + page.getNameValidationMessage()).toLowerCase(Locale.ROOT);

                Assert.assertTrue(
                                message.contains("trùng")
                                                || message.contains("tồn tại")
                                                || message.contains("duplicate")
                                                || message.contains("already exists"),

                                "Thông báo chưa giải thích rõ lỗi trùng tên");

                page.open();

                assertSnapshot(page, before);
        }

        @Test(dataProvider = "invalidCategoryNames", groups = { "regression" })
        public void testInvalidCategoryName(
                        String testCaseId,
                        boolean updateMode,
                        String invalidName) {

                // ==========================
                // ARRANGE
                // ==========================

                CategoryPage page = openAsAdmin();

                CategoryRow fixture = null;

                if (updateMode) {

                        fixture = createFixture(
                                        page, randomName("Invalid_Update"));
                }

                List<CategoryRow> before = page.getCategories();

                if (invalidName.length() > 150) {

                        invalidName = nameOfLength(
                                        page, invalidName.length());
                }

                log.info(
                                "{} | Mode: {} | Name length: {}",
                                testCaseId,
                                updateMode ? "UPDATE" : "CREATE",
                                invalidName.length());

                // ==========================
                // ACT
                // ==========================

                if (updateMode) {
                        page.editCategory(fixture.id());
                } else {
                        page.reset();
                }

                page.enterName(invalidName);

                String actualInput = page.getNameValue();

                log.info(
                                "[INPUT] Expected length: {} | Actual: {}",
                                invalidName.length(),
                                actualInput.length());

                // Kiểm tra trường hợp HTML giới hạn maxlength
                if (invalidName.length() > 150
                                && !actualInput.equals(invalidName)) {

                        Assert.assertEquals(
                                        page.getNameMaxLength(),
                                        "150",
                                        "Input giới hạn độ dài không đúng");

                        Assert.assertEquals(
                                        actualInput,
                                        invalidName.substring(0, 150),
                                        "Dữ liệu trong Input bị thay đổi bất thường");

                        log.info(
                                        "[CLIENT VALIDATION] Input blocked by maxlength");

                        // Không submit giá trị đã bị giới hạn

                } else {

                        Assert.assertEquals(
                                        actualInput,
                                        invalidName,
                                        "Input không nhận đúng Test Data");

                        page.save();

                        // ==========================
                        // ASSERT VALIDATION
                        // ==========================

                        assertValidationRejected(page);
                }

                // ==========================
                // ASSERT DATA INTEGRITY
                // ==========================

                assertSnapshot(page, before);

                page.open();

                assertSnapshot(page, before);

                // ==========================
                // CLEANUP
                // ==========================

                if (fixture != null) {
                        cleanup(page, fixture);
                }
        }

        private void assertValidationRejected(
                        CategoryPage page) {

                Assert.assertTrue(
                                page.isCategoryPageDisplayed(),
                                "Hệ thống không còn hiển thị trang Category "
                                                + "sau khi submit dữ liệu không hợp lệ");

                String clientError = page.getNameValidationMessage();

                String serverError = page.getVisibleErrorMessage();

                log.info(
                                "[CLIENT VALIDATION] {}",
                                clientError);

                log.info(
                                "[SERVER VALIDATION] {}",
                                serverError);

                Assert.assertTrue(

                                !clientError.isBlank()
                                                || !serverError.isBlank(),

                                "Hệ thống không có phản hồi Validation");

                Assert.assertTrue(
                                page.getVisibleSuccessMessage().isBlank(),
                                "Hệ thống báo thành công với dữ liệu sai");
        }

        @DataProvider(name = "invalidCategoryNames")
        public Object[][] invalidCategoryNames() {

                return new Object[][] {

                                { "TC_CAT_03", false, "" },

                                { "TC_CAT_12", false, "   " },

                                { "TC_CAT_19", false, "a".repeat(151) },

                                { "TC_CAT_21", true, "" },

                                { "TC_CAT_23", true, "a".repeat(151) }
                };
        }

        @Test(dataProvider = "validCategoryNames", groups = { "regression" })
        public void testValidNameBoundary(
                        String testCaseId,
                        int length) {

                // Arrange
                CategoryPage page = openAsAdmin();

                String name = nameOfLength(page, length);

                Assert.assertEquals(name.length(), length);

                log.info(
                                "{} | Name length: {}",
                                testCaseId,
                                name.length());

                // Act & Assert
                CategoryRow created = createFixture(page, name);

                Assert.assertEquals(
                                created.name().length(),
                                length,
                                "Tên danh mục bị cắt ngắn");

                // Cleanup
                cleanup(page, created);
        }

        @DataProvider(name = "validCategoryNames")
        public Object[][] validCategoryNames() {

                return new Object[][] {

                                { "TC_CAT_16", 1 },
                                { "TC_CAT_17", 149 },
                                { "TC_CAT_18", 150 }
                };
        }

        private String nameOfLength(
                        CategoryPage page, int length) {

                if (length == 1) {

                        for (char c = 'A'; c <= 'Z'; c++) {

                                String candidate = String.valueOf(c);

                                boolean exists = page.getCategories()
                                                .stream()
                                                .anyMatch(row -> row.name().trim()
                                                                .equalsIgnoreCase(candidate));

                                if (!exists) {
                                        return candidate;
                                }
                        }

                        throw new IllegalStateException(
                                        "Không còn tên một ký tự A-Z chưa sử dụng");
                }

                String prefix = randomName("BVA");

                return prefix
                                + "a".repeat(length - prefix.length());
        }

        private CategoryPage openAsAdmin() {

                LoginPage loginPage = new LoginPage(getDriver());

                loginPage.open();
                loginPage.login(ADMIN, PASSWORD);

                Assert.assertTrue(
                                loginPage.isLoggedIn(),
                                "Không thể đăng nhập ADMIN");

                Assert.assertEquals(
                                loginPage.getUserRole(),
                                "ADMIN");

                CategoryPage page = new CategoryPage(getDriver());

                page.open();

                Assert.assertEquals(
                                page.getCurrentPath(),
                                "/admin/category");

                Assert.assertTrue(
                                page.isCategoryPageDisplayed());

                return page;
        }

        private String randomName(String prefix) {

                return "CAT_" + prefix + "_"
                                + UUID.randomUUID()
                                                .toString()
                                                .substring(0, 8);
        }

        // So sánh dữ liệu không phụ thuộc thứ tự hiển thị
        private List<CategoryRow> sortRows(
                        List<CategoryRow> rows) {

                return rows.stream()
                                .sorted(
                                                Comparator.comparingInt(CategoryRow::id)
                                                                .thenComparing(CategoryRow::name))
                                .toList();
        }

        private void assertSnapshot(
                        CategoryPage page,
                        List<CategoryRow> expected) {

                Assert.assertEquals(
                                sortRows(page.getCategories()),
                                sortRows(expected),
                                "Danh sách danh mục không đúng mong đợi");
        }

        // Tạo dữ liệu riêng cho từng Test Case
        private CategoryRow createFixture(
                        CategoryPage page, String name) {

                List<CategoryRow> before = page.getCategories();

                Assert.assertFalse(page.existsByName(name));

                log.info("[TEST DATA] Creating: {}", name);

                // page.createCategory(name);
                page.reset();

                page.enterName(name);

                Assert.assertEquals(
                                page.getNameValue(),
                                name,
                                "Giá trị thực tế trong Input bị thay đổi");

                page.save();
                Assert.assertFalse(
                                page.getSuccessMessage().isBlank(),
                                "Không có thông báo thêm thành công");

                page.refresh();

                List<CategoryRow> matches = page.getCategories()
                                .stream()
                                .filter(row -> row.name().equals(name))
                                .toList();

                Assert.assertEquals(
                                matches.size(), 1,
                                "Phải tạo đúng một danh mục");

                CategoryRow created = matches.get(0);

                Assert.assertTrue(
                                before.stream()
                                                .noneMatch(row -> row.id() == created.id()),
                                "ID mới bị trùng với bản ghi cũ");

                List<CategoryRow> expected = new ArrayList<>(before);

                expected.add(created);

                assertSnapshot(page, expected);

                log.info(
                                "[TEST DATA] Created ID: {} | Name: {}",
                                created.id(), created.name());

                return created;
        }

        // Chỉ xóa dữ liệu do Test Case tạo ra
        private void cleanup(
                        CategoryPage page, CategoryRow row) {

                Assert.assertTrue(
                                page.getCategories().contains(row),
                                "Cleanup: dữ liệu không đúng, dừng xóa");

                log.info(
                                "[CLEANUP] ID: {} | Name: {}",
                                row.id(), row.name());

                page.deleteCategory(row.id());

                page.getSuccessMessage();

                page.refresh();

                Assert.assertFalse(
                                page.existsById(row.id()),
                                "Cleanup thất bại");
        }

        // ==========================================
        // TC_CAT_01 - READ
        // ==========================================

        @Test(groups = { "smoke", "regression" })
        public void TC_CAT_01_testCategoryList() {

                CategoryPage page = openAsAdmin();

                List<CategoryRow> categories = page.getCategories();

                Assert.assertTrue(
                                categories.size() >= 2,
                                "DB test phải có ít nhất 2 danh mục");

                // Đối chiếu dữ liệu seed từ SQLQuery1.sql
                Assert.assertTrue(
                                categories.contains(
                                                new CategoryRow(
                                                                1, "Định hướng nghề nghiệp IT")),
                                "Không tìm thấy danh mục seed ID 1");

                Assert.assertTrue(
                                categories.contains(
                                                new CategoryRow(
                                                                2, "Review CV & Phỏng vấn")),
                                "Không tìm thấy danh mục seed ID 2");

                long uniqueIds = categories.stream()
                                .map(CategoryRow::id)
                                .distinct()
                                .count();

                Assert.assertEquals(
                                uniqueIds,
                                (long) categories.size(),
                                "Danh sách có ID bị lặp");

                Assert.assertTrue(
                                page.hasManagementActions(),
                                "Thiếu thao tác quản lý danh mục");

                page.refresh();

                assertSnapshot(page, categories);
        }

        // ==========================================
        // TC_CAT_02 - CREATE
        // ==========================================

        @Test(groups = { "smoke", "regression" })
        public void TC_CAT_02_testCreateCategory() {

                CategoryPage page = openAsAdmin();

                String name = randomName("Create");

                CategoryRow created = createFixture(page, name);

                cleanup(page, created);
        }

        // ==========================================
        // TC_CAT_04 - EDIT FORM
        // ==========================================

        @Test(groups = { "regression" })
        public void TC_CAT_04_testLoadEditForm() {

                CategoryPage page = openAsAdmin();

                CategoryRow a = createFixture(
                                page, randomName("Edit_A"));

                CategoryRow b = createFixture(
                                page, randomName("Edit_B"));

                List<CategoryRow> before = page.getCategories();

                // Act
                page.editCategory(a.id());

                // Assert
                Assert.assertEquals(
                                page.getIdValue(),
                                String.valueOf(a.id()),
                                "Form đang sửa sai ID");

                Assert.assertEquals(
                                page.getNameValue(),
                                a.name(),
                                "Form hiển thị sai tên");

                Assert.assertFalse(page.isCreateMode());

                page.open();

                assertSnapshot(page, before);

                cleanup(page, a);
                cleanup(page, b);
        }

        // ==========================================
        // TC_CAT_05 - UPDATE
        // ==========================================

        @Test(groups = { "smoke", "regression" })
        public void TC_CAT_05_testUpdateCategory() {

                CategoryPage page = openAsAdmin();

                CategoryRow a = createFixture(
                                page, randomName("Update_A"));

                CategoryRow b = createFixture(
                                page, randomName("Update_B"));

                List<CategoryRow> before = page.getCategories();

                String newName = randomName("Updated");

                // Act
                page.editCategory(a.id());
                page.enterName(newName);
                page.save();

                // Assert
                Assert.assertFalse(
                                page.getSuccessMessage().isBlank());

                page.refresh();

                CategoryRow updated = new CategoryRow(a.id(), newName);

                List<CategoryRow> expected = before.stream()
                                .map(row -> row.id() == a.id() ? updated : row)
                                .toList();

                assertSnapshot(page, expected);

                cleanup(page, updated);
                cleanup(page, b);
        }

        // ==========================================
        // TC_CAT_06 - RESET FORM
        // ==========================================

        @Test(groups = { "regression" })
        public void TC_CAT_06_testResetForm() {

                CategoryPage page = openAsAdmin();

                CategoryRow a = createFixture(
                                page, randomName("Reset"));

                List<CategoryRow> before = page.getCategories();

                // Act
                page.editCategory(a.id());
                page.enterName(randomName("Draft"));

                // Không lưu, chỉ làm mới form
                page.reset();

                // Assert
                Assert.assertTrue(
                                page.isCreateMode(),
                                "Form chưa trở về chế độ thêm mới");

                Assert.assertEquals(
                                page.getNameValue(),
                                "",
                                "Form vẫn chứa dữ liệu cũ");

                assertSnapshot(page, before);

                cleanup(page, a);
        }

        // ==========================================
        // TC_CAT_07 - DELETE
        // ==========================================

        @Test(groups = { "smoke", "regression" })
        public void TC_CAT_07_testDeleteCategory() {

                CategoryPage page = openAsAdmin();

                CategoryRow a = createFixture(
                                page, randomName("Delete_A"));

                CategoryRow b = createFixture(
                                page, randomName("Delete_B"));

                List<CategoryRow> before = page.getCategories();

                // Act
                page.requestDelete(a.id());

                String alertText = page.waitForDeleteAlert().getText();

                Assert.assertFalse(
                                alertText.isBlank(),
                                "Thiếu nội dung xác nhận xóa");

                log.info("[DELETE CONFIRM] {}", alertText);

                page.confirmDelete();

                // Assert
                Assert.assertFalse(
                                page.getSuccessMessage().isBlank());

                page.refresh();

                List<CategoryRow> expected = before.stream()
                                .filter(row -> row.id() != a.id())
                                .toList();

                assertSnapshot(page, expected);

                // A đã bị xóa, chỉ cần cleanup B
                cleanup(page, b);
        }

        @Test(groups = { "regression" })
        public void TC_CAT_20_testVietnameseName() {

                CategoryPage page = openAsAdmin();

                String name = "Tư vấn kỹ năng nghề nghiệp "
                                + randomName("VN");

                CategoryRow created = createFixture(page, name);

                Assert.assertEquals(
                                created.name(),
                                name,
                                "Tên tiếng Việt bị mất dấu hoặc sai encoding");

                cleanup(page, created);
        }

        @DataProvider(name = "duplicateCategoryNames")
        public Object[][] duplicateCategoryNames() {

                return new Object[][] {

                                { "TC_CAT_13", false },

                                { "TC_CAT_14", true }
                };
        }

        @Test(dataProvider = "duplicateCategoryNames", groups = { "regression" })
        public void testDuplicateCategoryName(
                        String testCaseId,
                        boolean ignoreCase) {

                // Arrange
                CategoryPage page = openAsAdmin();

                CategoryRow existing = createFixture(
                                page, randomName("Duplicate"));

                List<CategoryRow> before = page.getCategories();

                String duplicateName = ignoreCase

                                ? existing.name().toLowerCase(Locale.ROOT)

                                : existing.name();

                log.info(
                                "{} | Existing ID: {}",
                                testCaseId,
                                existing.id());

                log.info(
                                "[EXISTING NAME] {}",
                                existing.name());

                log.info(
                                "[DUPLICATE INPUT] {}",
                                duplicateName);

                // Act
                page.reset();
                page.enterName(duplicateName);

                Assert.assertEquals(
                                page.getNameValue(),
                                duplicateName);

                page.save();

                // Assert
                assertDuplicateRejected(page, before);

                // Cleanup
                cleanup(page, existing);
        }

        @Test(groups = { "regression" })
        public void TC_CAT_15_testNormalizedDuplicate() {

                // Arrange
                CategoryPage page = openAsAdmin();

                String normalizedName = randomName("Trim");

                String paddedName = "  " + normalizedName + "  ";

                List<CategoryRow> before = page.getCategories();

                log.info(
                                "[RAW INPUT] '{}'",
                                paddedName);

                log.info(
                                "[EXPECTED NORMALIZED] '{}'",
                                normalizedName);

                // =================================
                // PHASE 1: Kiểm tra chuẩn hóa
                // =================================

                page.reset();
                page.enterName(paddedName);

                Assert.assertEquals(
                                page.getNameValue(),
                                paddedName);

                page.save();

                Assert.assertFalse(
                                page.getSuccessMessage().isBlank());

                page.refresh();

                List<CategoryRow> newRows = page.getCategories()
                                .stream()
                                .filter(row -> before.stream()
                                                .noneMatch(old -> old.id() == row.id()))
                                .toList();

                Assert.assertEquals(
                                newRows.size(),
                                1,
                                "Phải tạo đúng một danh mục");

                CategoryRow created = newRows.get(0);

                log.info(
                                "[STORED NAME] '{}'",
                                created.name());

                Assert.assertEquals(
                                created.name(),
                                normalizedName,
                                "Hệ thống chưa chuẩn hóa khoảng trắng");

                List<CategoryRow> expected = new ArrayList<>(before);

                expected.add(
                                new CategoryRow(
                                                created.id(),
                                                normalizedName));

                assertSnapshot(page, expected);

                // =================================
                // PHASE 2: Kiểm tra trùng tên
                // =================================

                String duplicate = " " + normalizedName + " ";

                page.reset();
                page.enterName(duplicate);

                Assert.assertEquals(
                                page.getNameValue(),
                                duplicate);

                page.save();

                assertDuplicateRejected(page, expected);

                // Cleanup
                cleanup(page, created);
        }

        @Test(groups = { "regression" })
        public void TC_CAT_22_testUpdateDuplicateName() {

                // Arrange
                CategoryPage page = openAsAdmin();

                CategoryRow a = createFixture(
                                page, randomName("Duplicate_A"));

                CategoryRow b = createFixture(
                                page, randomName("Duplicate_B"));

                List<CategoryRow> before = page.getCategories();

                log.info(
                                "[UPDATE TARGET] ID: {} | Name: {}",
                                a.id(),
                                a.name());

                log.info(
                                "[DUPLICATE TARGET] ID: {} | Name: {}",
                                b.id(),
                                b.name());

                // Act
                page.editCategory(a.id());
                page.enterName(b.name());

                Assert.assertEquals(
                                page.getNameValue(),
                                b.name());

                page.save();

                // Assert
                assertDuplicateRejected(page, before);

                // Cleanup
                cleanup(page, a);
                cleanup(page, b);
        }

        @Test(groups = { "regression" })
        public void TC_CAT_24_testUpdateSameName() {

                // Arrange
                CategoryPage page = openAsAdmin();

                CategoryRow existing = createFixture(
                                page, randomName("Same_Name"));

                List<CategoryRow> before = page.getCategories();

                // Act
                page.editCategory(existing.id());

                Assert.assertEquals(
                                page.getNameValue(),
                                existing.name());

                // Lưu lại mà không thay đổi tên
                page.save();

                // Assert
                Assert.assertTrue(
                                page.isCategoryPageDisplayed());

                String error = page.getVisibleErrorMessage();

                String success = page.getVisibleSuccessMessage();

                log.info("[ERROR MESSAGE] {}", error);

                log.info("[SUCCESS MESSAGE] {}", success);

                Assert.assertTrue(
                                error.isBlank(),
                                "Không được báo lỗi khi lưu tên của chính mình");

                assertSnapshot(page, before);

                page.refresh();

                assertSnapshot(page, before);

                // Cleanup
                cleanup(page, existing);
        }

        @Test(groups = {  "regression" })
        public void TC_CAT_08_testDeleteCategoryWithPackages() {

                // Arrange
                CategoryPage page = openAsAdmin();

                List<CategoryRow> matches = page.getCategories()
                                .stream()
                                .filter(row -> row.name().equals("CAT_Link_F08"))
                                .toList();

                Assert.assertEquals(
                                matches.size(),
                                1,
                                "Pre-condition: Chưa có đúng fixture TC_CAT_08");

                CategoryRow fixture = matches.get(0);

                List<CategoryRow> before = page.getCategories();

                log.info(
                                "[DELETE TARGET] ID: {} | Name: {}",
                                fixture.id(),
                                fixture.name());

                // Act
                page.deleteCategory(fixture.id());

                // Assert
                Assert.assertTrue(
                                page.isCategoryPageDisplayed(),
                                "Hệ thống không xử lý được thao tác xóa");

                assertSnapshot(page, before);

                String error = page.getVisibleErrorMessage();

                log.info("[DELETE ERROR] {}", error);

                Assert.assertTrue(
                                error.contains("gói tư vấn"),
                                "Thông báo chưa giải thích ràng buộc dữ liệu");

                Assert.assertTrue(
                                page.getVisibleSuccessMessage().isBlank(),
                                "Không được báo xóa thành công");

                page.refresh();

                assertSnapshot(page, before);
        }

        @Test(groups = { "regression" })
        public void TC_CAT_25_testCancelDelete() {

                // Arrange
                CategoryPage page = openAsAdmin();

                CategoryRow fixture = createFixture(
                                page, randomName("Cancel"));

                List<CategoryRow> before = page.getCategories();

                // Act
                page.requestDelete(fixture.id());

                String alertText = page.waitForDeleteAlert().getText();

                log.info("[CONFIRM MESSAGE] {}", alertText);

                page.cancelDelete();

                // Assert
                Assert.assertFalse(
                                alertText.isBlank(),
                                "Hộp xác nhận không có nội dung");

                Assert.assertTrue(
                                page.existsById(fixture.id()),
                                "Danh mục đã bị xóa dù người dùng chọn Cancel");

                assertSnapshot(page, before);

                page.refresh();

                assertSnapshot(page, before);

                // Cleanup
                cleanup(page, fixture);
        }

        @Test(groups = { "regression" })
        public void TC_CAT_26_testUpdateCategoryWithPackages() {

                // Arrange
                CategoryPage page = openAsAdmin();

                List<CategoryRow> matches = page.getCategories()
                                .stream()
                                .filter(row -> row.name().equals("CAT_Link_F26"))
                                .toList();

                Assert.assertEquals(
                                matches.size(),
                                1,
                                "Pre-condition: Chưa có đúng fixture TC_CAT_26");

                CategoryRow fixture = matches.get(0);

                List<CategoryRow> before = page.getCategories();

                String newName = randomName("Renamed");

                log.info(
                                "[LINKED CATEGORY] ID: {} | Name: {}",
                                fixture.id(),
                                fixture.name());

                // Act
                page.editCategory(fixture.id());

                page.enterName(newName);

                page.save();

                // Assert
                Assert.assertFalse(
                                page.getSuccessMessage().isBlank());

                page.refresh();

                CategoryRow updated = new CategoryRow(fixture.id(), newName);

                List<CategoryRow> expected = before.stream()
                                .map(row -> row.id() == fixture.id()
                                                ? updated
                                                : row)
                                .toList();

                assertSnapshot(page, expected);

                log.info(
                                "[UPDATED CATEGORY] ID: {} | Name: {}",
                                updated.id(),
                                updated.name());

                // Giữ fixture để đối chiếu liên kết trong SQL Server
        }

        @Test(groups = { "regression" })
        public void TC_CAT_28_testUpdateDeletedCategory() {

                // ===================================
                // ADMIN SESSION 1
                // ===================================

                CategoryPage page = openAsAdmin();

                CategoryRow fixture = createFixture(
                                page, randomName("Stale"));

                List<CategoryRow> before = page.getCategories();

                String newName = randomName("Stale_Update");

                String deleteUrl = URI.create(
                                getDriver().getCurrentUrl()).resolve(
                                                "/admin/category/delete/" + fixture.id())
                                .toString();

                // Admin 1 mở form sửa và giữ nguyên
                page.editCategory(fixture.id());

                Assert.assertEquals(
                                page.getIdValue(),
                                String.valueOf(fixture.id()));

                page.enterName(newName);

                log.info(
                                "[SESSION 1] Editing ID: {}",
                                fixture.id());

                // ===================================
                // ADMIN SESSION 2
                // ===================================

                WebDriver secondDriver = BrowserDriverFactory.createDriver();

                try {

                        LoginPage secondLogin = new LoginPage(secondDriver);

                        secondLogin.open();

                        secondLogin.login(ADMIN, PASSWORD);

                        Assert.assertTrue(
                                        secondLogin.isLoggedIn());

                        Assert.assertEquals(
                                        secondLogin.getUserRole(),
                                        "ADMIN");

                        CategoryPage secondPage = new CategoryPage(secondDriver);

                        secondPage.open();

                        log.info(
                                        "[SESSION 2] Deleting ID: {}",
                                        fixture.id());

                        secondPage.deleteCategory(fixture.id());

                        secondPage.getSuccessMessage();

                        secondPage.refresh();

                        Assert.assertFalse(
                                        secondPage.existsById(fixture.id()),
                                        "Session 2 chưa xóa được danh mục");

                } finally {

                        secondDriver.quit();

                        log.info("[SESSION 2] Browser closed");
                }

                // ===================================
                // SESSION 1 - SUBMIT STALE FORM
                // ===================================

                log.info(
                                "[SESSION 1] Saving deleted ID: {}",
                                fixture.id());

                page.save();

                // Không được xuất hiện trang lỗi hệ thống
                Assert.assertTrue(
                                page.isCategoryPageDisplayed(),
                                "Hệ thống không xử lý được form đã lỗi thời");

                String error = page.getVisibleErrorMessage();

                log.info("[STALE DATA ERROR] {}", error);

                List<CategoryRow> expected = before.stream()
                                .filter(row -> row.id() != fixture.id())
                                .toList();

                // Không được khôi phục hoặc tạo bản ghi mới
                assertSnapshot(page, expected);

                Assert.assertFalse(
                                error.isBlank(),
                                "Thiếu thông báo danh mục không còn tồn tại");

                Assert.assertTrue(
                                page.getVisibleSuccessMessage().isBlank(),
                                "Không được báo cập nhật thành công");

                page.refresh();

                assertSnapshot(page, expected);

                // ===================================
                // REPEAT DELETE
                // ===================================

                getDriver().get(deleteUrl);

                Assert.assertTrue(
                                page.isCategoryPageDisplayed(),
                                "Hệ thống lỗi khi xóa lại danh mục đã mất");

                String feedback = page.getVisibleErrorMessage() + " "
                                + page.getVisibleSuccessMessage();

                feedback = feedback.toLowerCase(Locale.ROOT);

                log.info("[REPEAT DELETE] {}", feedback);

                Assert.assertTrue(
                                feedback.contains("không tồn tại")
                                                || feedback.contains("không còn")
                                                || feedback.contains("not found")
                                                || feedback.contains("already deleted"),
                                "Phản hồi chưa cho biết danh mục đã không còn");

                assertSnapshot(page, expected);
        }

        @DataProvider(name = "unauthorizedRoles")
        public Object[][] unauthorizedRoles() {

                return new Object[][] {

                                { "TC_CAT_09", "GUEST", "" },

                                { "TC_CAT_10", "STUDENT", "student" },

                                { "TC_CAT_11", "CONSULTANT", "consultant1" }
                };
        }

        @Test(dataProvider = "unauthorizedRoles", groups = { "regression" })
        public void testUnauthorizedCategoryAccess(
                        String testCaseId,
                        String role,
                        String username) {

                // Arrange
                if (!role.equals("GUEST")) {

                        LoginPage login = new LoginPage(getDriver());

                        login.open();

                        login.login(username, PASSWORD);

                        Assert.assertTrue(
                                        login.isLoggedIn(),
                                        "Pre-condition: Đăng nhập thất bại");

                        Assert.assertEquals(
                                        login.getUserRole(),
                                        role);
                }

                CategoryPage page = new CategoryPage(getDriver());

                log.info("{} | Role: {}", testCaseId, role);

                // Act - truy cập URL trực tiếp
                page.open();

                log.info(
                                "[CURRENT PATH] {}",
                                page.getCurrentPath());

                // Assert - không lộ form quản trị
                By adminElements = By.cssSelector(
                                "section form[action*='/admin/category/save'],"
                                                + "section a[href*='/admin/category/delete/'],"
                                                + "section a[href*='/admin/category?editId=']");

                Assert.assertTrue(
                                getDriver().findElements(adminElements).isEmpty(),
                                "Người không có quyền vẫn nhận được nội dung quản trị");

                String response = getDriver()
                                .findElement(By.tagName("body"))
                                .getText()
                                .toLowerCase(Locale.ROOT);

                if (role.equals("GUEST")) {

                        Assert.assertTrue(
                                        page.getCurrentPath().equals("/auth/login"),
                                        "Guest chưa được yêu cầu đăng nhập");

                        Assert.assertTrue(
                                        getDriver().findElements(
                                                        By.cssSelector(
                                                                        "form[action*='/auth/login']"))
                                                        .stream().anyMatch(WebElement::isDisplayed),
                                        "Không hiển thị form đăng nhập");

                } else {

                        Assert.assertTrue(

                                        response.contains("không có quyền")
                                                        || response.contains("access denied")
                                                        || response.contains("forbidden"),

                                        "Thiếu phản hồi từ chối quyền truy cập");
                }
        }
}