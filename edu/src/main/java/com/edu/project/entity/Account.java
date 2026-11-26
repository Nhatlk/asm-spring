package com.edu.project.entity;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
public class Account {
  @NotBlank (message = "Tên đăng nhập không được để trống")
  @Size (min = 3, max = 30, message = "Tên đăng nhập phải từ 3 đến 30 ký tự")
  private String username;

  @NotBlank (message = "Mật khẩu không được để trống")
  @Size (min = 6, message = "Mật khẩu phải có ít nhất 6 ký tự")
  private String password;

  @NotBlank (message = "Họ và tên không được để trống")
  private String fullname;

  @NotBlank (message = "Email không đươc để trống")
  @Email (message = "Định dạng Email không hợp lệ")
  private String email;

  private String role;
  private Boolean active;
}
