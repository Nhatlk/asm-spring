package com.edu.project.repo.consultationRepo;

import com.edu.project.entity.Consultant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConsultantRepo extends JpaRepository<Consultant, Integer> {
    List<Consultant> findByActiveTrue();

    Optional<Consultant> findByAccount_Id(Integer accountId);

    List<Consultant> findBySpecialtyContainingIgnoreCase(String specialty);
}