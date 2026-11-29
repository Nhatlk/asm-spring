package com.edu.project.service.notify;

import org.springframework.stereotype.Service;

@Service("emailNotify")
public class EmailNotifyImpl implements NotificationService {
    @Override
    public String sendNotify(String recipient, String message) {
        return "[EMAIL] Đã gửi thông báo tới hộp thư " + recipient + ": " + message;
    }
}