package com.cfs.alert_service.notification_layer;

import org.springframework.stereotype.Component;

@Component
public class EmailSender implements NotificationSender {

    @Override
    public void send(Long userId, String message) {

        System.out.println("Email sent to user " + userId + ": " + message);
    }
}
