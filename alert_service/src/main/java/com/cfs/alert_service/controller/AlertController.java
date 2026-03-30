package com.cfs.alert_service.controller;

import com.cfs.alert_service.dto.request.AlertRequestDto;
import com.cfs.alert_service.dto.response.AlertResponseDto;
import com.cfs.alert_service.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @PostMapping({"", "/"})
    public AlertResponseDto create(@RequestBody AlertRequestDto request) {
        return alertService.createAlert(request);
    }
}
