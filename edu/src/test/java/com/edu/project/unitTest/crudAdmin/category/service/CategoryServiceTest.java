package com.edu.project.unitTest.crudAdmin.category.service;


import com.edu.project.entity.ConsultationCategory;
import com.edu.project.entity.ConsultationPackage;
import com.edu.project.unitTest.crudAdmin.CategoryFixture;
import com.edu.project.service.ConsultationService;

import com.edu.project.repo.consultationCategoryRepo.ConsultationCategoryRepository;

import com.edu.project.repo.consultationPackageRepo.ConsultationPackageRepo;

import com.edu.project.repo.consultationRepo.ConsultantRepo;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static com.edu.project.unitTest.crudAdmin.CategoryFixture.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

  @Mock
  private ConsultationCategoryRepository categoryRepository;

  @Mock
  private ConsultationPackageRepo packageRepository;

  @Mock
  private ConsultantRepo consultantRepository;

  @InjectMocks
  private ConsultationService service;

  // TC_CAT_01
  // Danh sách có dữ liệu hoặc rỗng
  @ParameterizedTest
  @ValueSource(booleans = { true, false })
  void shouldReturnCategoryList(boolean hasData) {

    // Arrange
    List<ConsultationCategory> expected = hasData
        ? CategoryFixture.categories()
        : List.of();

    when(categoryRepository.findAll())
        .thenReturn(expected);

    // Act
    List<ConsultationCategory> result = service.getAllCategories();

    // Assert
    assertNotNull(result);
    assertEquals(expected.size(), result.size());
    assertEquals(expected, result);
  }

  // TC_CAT_04 + ID không tồn tại
  @ParameterizedTest
  @ValueSource(booleans = { true, false })
  void shouldFindCategoryById(boolean exists) {

    // Arrange
    ConsultationCategory category = existingCategory();

    when(categoryRepository.findById(ID))
        .thenReturn(exists
            ? Optional.of(category)
            : Optional.empty());

    // Act
    ConsultationCategory result = service.getCategoryById(ID);

    // Assert
    if (exists) {
      assertNotNull(result);
      assertEquals(ID, result.getId());
      assertEquals(NAME, result.getName());
    } else {
      assertNull(result);
    }
  }

  // TC_CAT_02, TC_CAT_05
  @ParameterizedTest
  @ValueSource(booleans = { false, true })
  void shouldSaveCategory(boolean isUpdate) {

    // Arrange
    ConsultationCategory input = isUpdate
        ? updatedCategory()
        : newCategory();

    ConsultationCategory saved = create(ID, input.getName());

    when(categoryRepository.save(input))
        .thenReturn(saved);

    // Act
    ConsultationCategory result = service.saveCategory(input);

    // Assert
    assertNotNull(result);
    assertEquals(ID, result.getId());
    assertEquals(input.getName(), result.getName());

    verify(categoryRepository).save(input);
  }

  // TC_CAT_07, TC_CAT_08
  @ParameterizedTest
  @ValueSource(booleans = { false, true })
  void shouldDeleteOnlyWhenCategoryHasNoPackages(
      boolean hasPackages) {

    // Arrange
    List<ConsultationPackage> packages = hasPackages
        ? List.of(new ConsultationPackage())
        : List.of();

    when(packageRepository.findByCategory_Id(ID))
        .thenReturn(packages);

    // Act
    boolean result = service.deleteCategory(ID);

    // Assert
    assertEquals(!hasPackages, result);

    if (hasPackages) {
      verify(categoryRepository, never())
          .deleteById(ID);
    } else {
      verify(categoryRepository)
          .deleteById(ID);
    }
  }
}
