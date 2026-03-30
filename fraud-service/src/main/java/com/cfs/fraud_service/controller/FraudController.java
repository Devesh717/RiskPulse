package com.cfs.fraud_service.controller;

import com.cfs.fraud_service.dto.request.FraudRequestDto;
import com.cfs.fraud_service.dto.response.FraudResponseDto;
import com.cfs.fraud_service.service.FraudService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/fraud")
@RequiredArgsConstructor
public class FraudController {

    private final FraudService fraudService;

    @PostMapping({"/evaluate", "/evaluate/"})
    public FraudResponseDto evaluate(@RequestBody FraudRequestDto fraudRequestDto) {
        log.info("Fraud evaluation requested for userId={}, amount={}",
                fraudRequestDto.getUserId(), fraudRequestDto.getAmount());
        return fraudService.evaluate(fraudRequestDto);
    }
}
