package com.cfs.fraud_service.service;

import com.cfs.fraud_service.dto.request.FraudRequestDto;
import com.cfs.fraud_service.dto.response.FraudResponseDto;

public interface FraudService {
    FraudResponseDto evaluate(FraudRequestDto request);
}
