package com.cfs.fraud_service.rules;

import com.cfs.fraud_service.dto.request.FraudRequestDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class LimitRule implements FraudRule{
    @Override
    public FraudResult evaluate(FraudRequestDto request) {
        List<String> reasons = new ArrayList<>();
        int score = 0;

        if (request.getMaxAllowed() != null &&
                request.getAmount() > request.getMaxAllowed()) {

            score += 100;
            reasons.add("Amount exceeds maximum allowed limit");
        }

        return new FraudResult(score, reasons);
    }
}
