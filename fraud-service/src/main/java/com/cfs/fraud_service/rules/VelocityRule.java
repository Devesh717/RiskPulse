package com.cfs.fraud_service.rules;

import com.cfs.fraud_service.dto.request.FraudRequestDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class VelocityRule implements FraudRule{
    @Override
    public FraudResult evaluate(FraudRequestDto request) {
        List<String> reasons = new ArrayList<>();
        int score = 0;

        Integer transactionCount = request.getTransactionsLastMinute();

        if (transactionCount != null) {
            if (transactionCount > 10) {
                score += 40;
                reasons.add("Very high transaction velocity");
            } else if (transactionCount > 5) {
                score += 25;
                reasons.add("High transaction velocity");
            }
        }

        return new FraudResult(score, reasons);
    }
}
