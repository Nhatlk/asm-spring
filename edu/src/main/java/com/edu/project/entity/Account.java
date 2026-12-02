package com.edu.project.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "Accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @NotBlank(message = "Tên đăng nhập không được để trống")
    @Size(min = 3, max = 50, message = "Tên đăng nhập phải từ 3 đến 50 ký tự")
    @Column(name = "username", columnDefinition = "NVARCHAR(50)", nullable = false, unique = true)
    private String username;

    @NotBlank(message = "Mật khẩu không được để trống")
    @Size(min = 3, max = 255, message = "Mật khẩu phải từ 3 ký tự trở lên")
    @Column(name = "password", length = 255, nullable = false)
    private String password;

    @NotBlank(message = "Họ và tên không được để trống")
    @Column(name = "fullname", columnDefinition = "NVARCHAR(100)", nullable = false)
    private String fullname;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Định dạng Email không hợp lệ")
    @Column(name = "email", length = 100, nullable = false, unique = true)
    private String email;

    @Builder.Default
    @Column(name = "role", columnDefinition = "NVARCHAR(20)", nullable = false)
    private String role = "STUDENT"; // ADMIN / CONSULTANT / STUDENT

    @Builder.Default
    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToOne(mappedBy = "account")
    private Consultant consultant;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "account")
    private List<Booking> bookings;
}