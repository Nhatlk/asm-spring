package com.edu.project.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder 
public class MailInfoDto {
    @Builder.Default
    private String from = "CareerPath Portal <noreply@careerpath.edu.vn>";
    private String to;
    private String cc;
    private String bcc;
    private String subject;
    private String body;
    private String filenames;
}
