package com.edu.project.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ConsultationPackages")
public class ConsultationPackage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @NotNull(message = "Vui lòng chọn loại tư vấn")
    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private ConsultationCategory category;

    @NotBlank(message = "Tên gói tư vấn không được để trống")
    @Column(name = "name", columnDefinition = "NVARCHAR(150)", nullable = false)
    private String name;

    @Column(name = "image", columnDefinition = "NVARCHAR(255)")
    private String image;

    @NotNull(message = "Giá gói tư vấn không được để trống")
    @Min(value = 0, message = "Giá không được nhỏ hơn 0")
    @Column(name = "price", precision = 18, scale = 2, nullable = false)
    private BigDecimal price;

    @NotNull(message = "Thời lượng không được để trống")
    @Min(value = 15, message = "Thời lượng tối thiểu 15 phút")
    @Column(name = "duration", nullable = false)
    private Integer duration;

    @Column(name = "description", columnDefinition = "NVARCHAR(500)")
    private String description;

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "consultationPackage")
    private List<BookingDetail> bookingDetails;
}