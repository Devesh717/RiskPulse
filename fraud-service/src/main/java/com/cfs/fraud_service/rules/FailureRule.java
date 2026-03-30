package com.cfs.fraud_service.rules;

import com.cfs.fraud_service.dto.request.FraudRequestDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class FailureRule implements FraudRule{
    @Override
    public FraudResult evaluate(FraudRequestDto request) {
        List<String> reasons = new ArrayList<>();
        int score = 0;

        Integer failures = request.getRecentFailures();

        if (failures != null) {
            if (failures > 5) {
                score += 40;
                reasons.add("Multiple recent failed transactions");
            } else if (failures > 2) {
                score += 20;
                reasons.add("Some recent failed transactions");
            }
        }

        return new FraudResult(score, reasons);
    }
}
