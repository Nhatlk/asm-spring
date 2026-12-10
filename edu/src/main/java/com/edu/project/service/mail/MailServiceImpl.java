package com.edu.project.service.mail;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.edu.project.dto.MailInfoDto;
import com.edu.project.entity.Account;
import com.edu.project.dto.BookingRecordDto;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;



@Service
public class MailServiceImpl implements MailService {

    @Autowired
    private JavaMailSender mailSender;

    // Dùng synchronizedList để an toàn khi nhiều người đặt lịch cùng lúc
    private final List<MailInfoDto> queueList = Collections.synchronizedList(new ArrayList<>());

    // 1. Khai báo Queue an toàn đa luồng (Không cần synchronizedList)
    // dùng array thì hiệu năng ko tốt hơn 
    // nếu chạy đa luồng thì nên dùng ConcurrentLinkedQueue
    //private final Queue<MailInfo> mailQueue = new ConcurrentLinkedQueue<>();

    @Override
    public void send(MailInfoDto mail) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "utf-8");

        helper.setFrom(mail.getFrom());
        helper.setReplyTo(mail.getFrom());
        helper.setTo(mail.getTo());

        if (mail.getCc() != null && !mail.getCc().isBlank()) {
            helper.setCc(mail.getCc());
        }
        if (mail.getBcc() != null && !mail.getBcc().isBlank()) {
            helper.setBcc(mail.getBcc());
        }

        helper.setSubject(mail.getSubject());
        helper.setText(mail.getBody(), true);

        // Đính kèm file nếu có
        if (mail.getFilenames() != null && !mail.getFilenames().isBlank()) {
            for (String filename : mail.getFilenames().split("[,;]+")) {
                File file = new File(filename.trim());
                if (file.exists()) {
                    helper.addAttachment(file.getName(), file);
                }
            }
        }

        mailSender.send(message);
    }

    @Override
    public void queue(MailInfoDto mail) {
        queueList.add(mail);
    }

    // Tiến trình chạy nền mỗi 3 giây quét hàng đợi và gửi mail
    @Scheduled(fixedDelay = 3000)
    public void runBackgroundMailWorker() {
        while (!queueList.isEmpty()) {
            MailInfoDto mail = queueList.remove(0); // remove và return element
            try {
                this.send(mail);
                System.out.println("✅ [MailService] Đã gửi mail thành công tới: " + mail.getTo());
            } catch (Exception e) {
                System.err.println("⚠️ [MailService] Lỗi gửi mail tới " + mail.getTo() + ": " + e.getMessage());
            }
        }
    }

    // =========================================================================
    // CÁC MẪU EMAIL NGHIỆP VỤ ĐÓNG GÓI SẴN (CHỈ CẦN GỌI HÀM LÀ ĐẨY VÀO QUEUE)
    // =========================================================================

    @Override
    public void sendBookingConfirmation(BookingRecordDto record) {
        if (record == null || record.getEmail() == null)
            return;

        String pkgName = record.getConsultationPackage() != null ? record.getConsultationPackage().getName() : "N/A";
        String conName = record.getConsultant() != null ? record.getConsultant().getConsultantName() : "N/A";

        String subject = "[CareerPath Portal] Xác nhận đặt lịch tư vấn #BK0" + record.getId();
        String body = "<div style='background-color:#f6f8fa; padding:30px 15px; font-family:Arial,sans-serif;'>"
                + "  <div style='max-width:520px; margin:0 auto; background:#ffffff; border-radius:8px; padding:24px; border:1px solid #d0d7de;'>"
                + "    <h2 style='color:#0d6efd; margin-top:0;'>Xác Nhận Đặt Lịch Tư Vấn Thành Công</h2>"
                + "    <p>Xin chào <strong>" + record.getFullName() + "</strong>,</p>"
                + "    <p>Hệ thống <strong>CareerPath Booking Portal</strong> đã ghi nhận lịch hẹn của bạn:</p>"
                + "    <div style='background:#f8f9fa; padding:15px; border-left:4px solid #0d6efd; margin:15px 0;'>"
                + "      <p style='margin:4px 0;'><strong>Mã lịch hẹn:</strong> #BK0" + record.getId() + "</p>"
                + "      <p style='margin:4px 0;'><strong>Gói tư vấn:</strong> " + pkgName + "</p>"
                + "      <p style='margin:4px 0;'><strong>Chuyên viên:</strong> " + conName + "</p>"
                + "      <p style='margin:4px 0;'><strong>Thời gian:</strong> " + record.getPreferredTime() + " | Ngày "
                + record.getPreferredDate() + "</p>"
                + "      <p style='margin:4px 0;'><strong>Trạng thái:</strong> " + record.getStatus() + "</p>"
                + "    </div>"
                + "    <p style='color:#57606a; font-size:13px;'>Trân trọng,<br><strong>Đội ngũ CareerPath Portal - FPT Polytechnic</strong></p>"
                + "  </div>"
                + "</div>";

        this.queue(record.getEmail(), subject, body);
    }

    @Override
    public void sendOtpVerification(String toEmail, String fullName, String otpCode) {
        if (toEmail == null)
            return;

        String subject = "[CareerPath Portal] Mã xác thực OTP của bạn";
        String body = "<div style='background-color:#f6f8fa; padding:30px 15px; font-family:Arial,sans-serif;'>"
                + "  <div style='max-width:480px; margin:0 auto; background:#ffffff; border-radius:8px; padding:24px; border:1px solid #d0d7de; text-align:center;'>"
                + "    <h2 style='color:#0d6efd; margin-top:0;'>Xác Minh Danh Tính Tài Khoản</h2>"
                + "    <p>Xin chào <strong>" + (fullName != null ? fullName : toEmail)
                + "</strong>, đây là mã OTP của bạn:</p>"
                + "    <div style='font-size:32px; font-weight:bold; letter-spacing:8px; color:#212529; background:#f8f9fa; padding:14px; border-radius:6px; border:1px dashed #adb5bd; margin:20px 0;'>"
                + otpCode
                + "    </div>"
                + "    <p style='font-size:13px; color:#57606a;'>Mã có hiệu lực trong <strong>15 phút</strong>. Vui lòng không chia sẻ mã này cho bất kỳ ai.</p>"
                + "  </div>"
                + "</div>";

        this.queue(toEmail, subject, body);
    }

    @Override
    public void sendWelcomeAccount(Account account) {
        if (account == null || account.getEmail() == null)
            return;

        String subject = "[CareerPath Portal] Chào mừng thành viên mới!";
        String body = "<div style='font-family:Arial,sans-serif; padding:20px; border:1px solid #e0e0e0; border-radius:8px; max-width:520px;'>"
                + "<h2 style='color:#198754; margin-top:0;'>Chào mừng " + account.getFullname() + "!</h2>"
                + "<p>Tài khoản <strong>" + account.getUsername()
                + "</strong> của bạn đã được kích hoạt thành công tại hệ thống <strong>CareerPath Booking Portal</strong>.</p>"
                + "<p>Bạn có thể đăng nhập ngay để đặt lịch tư vấn định hướng nghề nghiệp 1-1 cùng các chuyên gia.</p>"
                + "</div>";

        this.queue(account.getEmail(), subject, body);
    }

    @Override
    public void sendForgotPassword(Account account, String newPassword) {

        if (account == null || account.getEmail() == null)
            return;

        String subject = "[CareerPath Portal] Cấp lại mật khẩu đăng nhập";
        String body = "<div style='font-family:Arial,sans-serif; padding:20px; border:1px solid #e0e0e0; border-radius:8px; max-width:520px;'>"
                + "<h3 style='color:#dc3545; margin-top:0;'>Khôi Phục Mật Khẩu Tài Khoản</h3>"
                + "<p>Xin chào <strong>" + account.getFullname() + "</strong>,</p>"
                + "<p>Mật khẩu mới của bạn là: <strong style='font-size:18px; color:#0d6efd;'>" + newPassword
                + "</strong></p>"
                + "<p style='font-size:13px; color:#6c757d;'>Vui lòng đăng nhập và đổi lại mật khẩu để đảm bảo an toàn.</p>"
                + "</div>";

        this.queue(account.getEmail(), subject, body);
    }
}
