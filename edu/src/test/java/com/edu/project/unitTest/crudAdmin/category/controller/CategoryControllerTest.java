package com.edu.project.unitTest.crudAdmin.category.controller;


import com.edu.project.controller.AdminController;
import com.edu.project.entity.ConsultationCategory;
import com.edu.project.service.ConsultationService;
import com.edu.project.service.BookingService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.CsvSource;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support
        .RedirectAttributesModelMap;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static com.edu.project.unitTest.crudAdmin.CategoryFixture.*;

@ExtendWith(MockitoExtension.class)
class CategoryControllerTest {

    @Mock
    private ConsultationService consultationService;

    @Mock
    private BookingService bookingService;

    @InjectMocks
    private AdminController controller;

    private ExtendedModelMap model;
    private RedirectAttributesModelMap redirect;

    private static final String VIEW = "admin/category";

    private static final String REDIRECT =
            "redirect:/admin/category";

    @BeforeEach
    void setUp() {
        model = new ExtendedModelMap();
        redirect = new RedirectAttributesModelMap();
    }

    // ========== HELPER METHODS ==========

    private Object flash(String key) {
        return redirect.getFlashAttributes().get(key);
    }

    private ConsultationCategory getCategoryForm() {
        return (ConsultationCategory)
                model.get("categoryForm");
    }

    private void givenCategoryList() {
        when(consultationService.getAllCategories())
                .thenReturn(categories());
    }

    // ========== TEST METHODS ==========

    // TC_CAT_01
    @Test
    void shouldDisplayCategoryList() {

        // Arrange
        givenCategoryList();

        // Act
        String result =
                controller.categoryIndex(null, model);

        // Assert
        assertEquals(VIEW, result);

        assertEquals(categories(),
                model.get("categories"));

        assertNotNull(getCategoryForm());
        assertNull(getCategoryForm().getId());
    }

    // TC_CAT_04 + ID không tồn tại
    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void shouldLoadEditForm(boolean exists) {

        // Arrange
        givenCategoryList();

        ConsultationCategory category =
                existingCategory();

        when(consultationService.getCategoryById(ID))
                .thenReturn(exists ? category : null);

        // Act
        String result =
                controller.categoryIndex(ID, model);

        // Assert
        assertEquals(VIEW, result);
        assertNotNull(getCategoryForm());

        if (exists) {
            assertEquals(ID, getCategoryForm().getId());
            assertEquals(NAME, getCategoryForm().getName());
        } else {
            assertNull(getCategoryForm().getId());
        }
    }

    // TC_CAT_02, TC_CAT_05
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void shouldSaveValidCategory(boolean isUpdate) {

        // Arrange
        ConsultationCategory category = isUpdate
                ? updatedCategory()
                : newCategory();

        // Act
        String result =
                controller.saveCategory(category, redirect);

        // Assert
        assertEquals(REDIRECT, result);

        assertEquals(
                "Lưu loại tư vấn thành công!",
                flash("successMessage"));

        assertNull(flash("errorMessage"));

        verify(consultationService)
                .saveCategory(category);
    }

    // TC_CAT_03, TC_CAT_12 + null
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectInvalidCategoryName(String name) {

        // Arrange
        ConsultationCategory category =
                create(null, name);

        // Act
        String result =
                controller.saveCategory(category, redirect);

        // Assert
        assertEquals(REDIRECT, result);

        assertEquals(
                "Tên loại tư vấn không được để trống!",
                flash("errorMessage"));

        assertNull(flash("successMessage"));

        verify(consultationService, never())
                .saveCategory(any());
    }

    // TC_CAT_07, TC_CAT_08
    @ParameterizedTest
    @CsvSource({
        "true, successMessage, Đã xóa loại tư vấn!",
        "false, errorMessage, Không thể xóa loại tư vấn đang chứa gói tư vấn!"
    })
    void shouldDisplayCorrectDeleteMessage(
            boolean deleted,
            String messageKey,
            String expectedMessage) {

        // Arrange
        when(consultationService.deleteCategory(ID))
                .thenReturn(deleted);

        // Act
        String result =
                controller.deleteCategory(ID, redirect);

        // Assert
        assertEquals(REDIRECT, result);
        assertEquals(expectedMessage, flash(messageKey));

        verify(consultationService)
                .deleteCategory(ID);
    }
}
