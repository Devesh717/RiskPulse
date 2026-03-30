package com.cfs.alert_service.service;

import com.cfs.alert_service.dto.request.AlertRequestDto;
import com.cfs.alert_service.dto.response.AlertResponseDto;

public interface AlertService {
    AlertResponseDto createAlert(AlertRequestDto request);
}
