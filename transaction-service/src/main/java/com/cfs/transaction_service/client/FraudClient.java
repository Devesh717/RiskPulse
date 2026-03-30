package com.cfs.transaction_service.client;

import com.cfs.transaction_service.dto.request.FraudRequestDto;
import com.cfs.transaction_service.dto.response.FraudResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "fraud-service", path = "/api/fraud")
public interface FraudClient {

    @PostMapping("/evaluate")
    FraudResponseDto evaluate(@RequestBody FraudRequestDto request);
}
