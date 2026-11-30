package com.edu.project.unitTest.crudAdmin;

import com.edu.project.entity.ConsultationCategory;

import java.util.List;

public final class CategoryFixture {

  public static final Integer ID = 1;

  public static final String NAME = "Tư vấn Du học & Học bổng IT";

  public static final String UPDATED_NAME = "Tư vấn Du học & Học bổng Quốc tế";

  private CategoryFixture() {
  }

  public static ConsultationCategory create(
      Integer id, String name) {

    return ConsultationCategory.builder()
        .id(id)
        .name(name)
        .build();
  }

  public static ConsultationCategory existingCategory() {
    return create(ID, NAME);
  }

  public static ConsultationCategory newCategory() {
    return create(null, NAME);
  }

  public static ConsultationCategory updatedCategory() {
    return create(ID, UPDATED_NAME);
  }

  public static List<ConsultationCategory> categories() {
    return List.of(
        existingCategory(),
        create(2, "Tư vấn học tập"),
        create(3, "Tư vấn nghề nghiệp"),
        create(4, "Tư vấn kỹ năng"));
  }
}