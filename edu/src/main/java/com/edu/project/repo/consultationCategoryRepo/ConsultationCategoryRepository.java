package com.edu.project.repo.consultationCategoryRepo;


import com.edu.project.entity.ConsultationCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsultationCategoryRepository extends JpaRepository<ConsultationCategory, Integer> {
}