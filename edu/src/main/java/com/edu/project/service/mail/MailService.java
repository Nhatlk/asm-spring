package com.edu.project.service.mail;

import com.edu.project.dto.MailInfoDto;
import com.edu.project.entity.Account;
import com.edu.project.dto.BookingRecordDto;

import jakarta.mail.MessagingException;

public interface MailService {
    void send(MailInfoDto mail) throws MessagingException;
    void queue(MailInfoDto mail);
    default void queue(String to, String subject, String body) {
        this.queue(MailInfoDto.builder().to(to).subject(subject).body(body).build());
    }
    
    void sendBookingConfirmation(BookingRecordDto record);
    void sendOtpVerification(String toEmail, String fullName, String otpCode);
    void sendWelcomeAccount(Account account);
    void sendForgotPassword(Account account, String newPassword);

}
