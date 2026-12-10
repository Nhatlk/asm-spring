package com.edu.project.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

import com.edu.project.entity.Consultant;
import com.edu.project.entity.ConsultationPackage;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder 
public class BookingRecordDto {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private ConsultationPackage consultationPackage;
    private Consultant consultant;
    private LocalDate preferredDate;
    private String preferredTime;
    private String note;
    private String attachmentFileName;
    private String status;      // NEW / CONFIRMED / CANCELLED
    private Date createdAt;
}