package com.cfs.transaction_service.client;

import com.cfs.transaction_service.dto.request.AlertRequestDto;
import com.cfs.transaction_service.dto.response.AlertResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "alert-service", path = "/alerts")
public interface AlertClient {

    @PostMapping
    AlertResponseDto sendAlert(@RequestBody AlertRequestDto request);
}
