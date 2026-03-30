package com.cfs.alert_service.notification_layer;


public interface NotificationSender {
    void send(Long userId, String message);
}
