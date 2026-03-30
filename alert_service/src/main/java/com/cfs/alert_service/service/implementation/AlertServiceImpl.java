package com.cfs.alert_service.service.implementation;

import com.cfs.alert_service.dto.request.AlertRequestDto;
import com.cfs.alert_service.dto.response.AlertResponseDto;
import com.cfs.alert_service.entity.Alert;
import com.cfs.alert_service.notification_layer.NotificationSender;
import com.cfs.alert_service.repository.AlertRepository;
import com.cfs.alert_service.service.AlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertServiceImpl implements AlertService {

    private final AlertRepository alertRepository;
    private final List<NotificationSender> senders;

    @Override
    public AlertResponseDto createAlert(AlertRequestDto request) {
        log.info("Creating alert for transactionId={}, userId={}, type={}",
                request.getTransactionId(), request.getUserId(), request.getType());
        Alert alert = Alert.builder()
                .transactionId(request.getTransactionId())
                .userId(request.getUserId())
                .type(request.getType())
                .message(request.getMessage())
                .status("CREATED")
                .createdAt(LocalDateTime.now())
                .build();

        alertRepository.save(alert);

        sendNotificationAsync(alert);

        return new AlertResponseDto("SUCCESS", "Alert created");
    }

    @Async
    public void sendNotificationAsync(Alert alert) {

        try {
            for (NotificationSender sender : senders) {
                sender.send(alert.getUserId(), alert.getMessage());
            }

            alert.setStatus("SENT");
            log.info("Alert notifications sent for transactionId={}", alert.getTransactionId());

        } catch (Exception e) {
            alert.setStatus("FAILED");
            log.error("Alert notifications failed for transactionId={}", alert.getTransactionId(), e);
        }

        alertRepository.save(alert);
    }
}
