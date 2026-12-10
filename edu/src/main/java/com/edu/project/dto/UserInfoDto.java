package com.edu.project.dto;

import com.edu.project.entity.Account;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder.Default;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoDto implements Serializable {
    private Integer id;
    private String username;
    private String fullname;
    private String email;
    private String role; // ADMIN / CONSULTANT / STUDENT
    private Integer consultantId; // Khác null nếu là CONSULTANT
    @Default
    private int session_version = 1;

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }

    public boolean isConsultant() {
        return "CONSULTANT".equalsIgnoreCase(this.role);
    }

    public boolean isStudent() {
        return "STUDENT".equalsIgnoreCase(this.role);
    }

    public static UserInfoDto fromAccount(Account acc) {
        if (acc == null) return null;
        return UserInfoDto.builder()
                .id(acc.getId())
                // .username(acc.getUsername())
                .fullname(acc.getFullname())
                .email(acc.getEmail())
                .role(acc.getRole())
                .consultantId(acc.getConsultant() != null ? acc.getConsultant().getId() : null)
                .build();
    }
}