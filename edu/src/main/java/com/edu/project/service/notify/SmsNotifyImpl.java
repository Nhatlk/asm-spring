package com.edu.project.service.notify;

import org.springframework.stereotype.Service;

@Service("smsNotify")
public class SmsNotifyImpl implements NotificationService {
    @Override
    public String sendNotify(String recipient, String message) {
        return "[SMS] Đã gửi tin nhắn tới SĐT " + recipient + ": " + message;
    }
}