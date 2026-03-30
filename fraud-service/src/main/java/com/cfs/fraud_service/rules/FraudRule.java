package com.cfs.fraud_service.rules;

import com.cfs.fraud_service.dto.request.FraudRequestDto;

public interface FraudRule {
    FraudResult evaluate(FraudRequestDto request);
}
