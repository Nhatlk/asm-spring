package com.edu.project.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Consultants")
public class Consultant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @OneToOne
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    private Account account;

    @NotBlank(message = "Tên hiển thị chuyên viên không được để trống")
    @Column(name = "consultant_name", columnDefinition = "NVARCHAR(150)", nullable = false)
    private String consultantName;

    @NotBlank(message = "Chuyên môn không được để trống")
    @Column(name = "specialty", columnDefinition = "NVARCHAR(150)", nullable = false)
    private String specialty;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "consultant")
    private List<BookingDetail> bookingDetails;
}