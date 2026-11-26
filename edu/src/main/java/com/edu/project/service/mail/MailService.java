package com.edu.project.service.mail;

import com.edu.project.dto.MailInfo;
import com.edu.project.entity.Account;
import com.edu.project.entity.BookingRecord;

import jakarta.mail.MessagingException;

public interface MailService {
    void send(MailInfo mail) throws MessagingException;
    void queue(MailInfo mail);
    default void queue(String to, String subject, String body) {
        this.queue(MailInfo.builder().to(to).subject(subject).body(body).build());
    }
    
    void sendBookingConfirmation(BookingRecord record);
    void sendOtpVerification(String toEmail, String fullName, String otpCode);
    void sendWelcomeAccount(Account account);
    void sendForgotPassword(Account account, String newPassword);

}
