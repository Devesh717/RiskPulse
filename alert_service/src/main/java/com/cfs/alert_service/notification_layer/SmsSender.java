package com.cfs.alert_service.notification_layer;

import org.springframework.stereotype.Component;

@Component
public class SmsSender implements NotificationSender {

    @Override
    public void send(Long userId, String message) {

        System.out.println("SMS sent to user " + userId + ": " + message);
    }
}
