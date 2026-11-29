package com.edu.project.service.notify;

import org.springframework.stereotype.Service;

@Service("webNotify")
public class WebNotifyImpl implements NotificationService {
    @Override
    public String sendNotify(String recipient, String message) {
        return "[WEB PUSH] Hiển thị thông báo trên cổng thông tin cho " + recipient + ": " + message;
    }
}