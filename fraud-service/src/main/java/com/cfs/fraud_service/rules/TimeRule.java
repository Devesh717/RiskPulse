package com.cfs.fraud_service.rules;

import com.cfs.fraud_service.dto.request.FraudRequestDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class TimeRule implements FraudRule{
    @Override
    public FraudResult evaluate(FraudRequestDto request) {
        List<String> reasons = new ArrayList<>();
        int score = 0;

        Integer hour = request.getTransactionHour();
        Set<Integer> activeHours = request.getUserActiveHours();

        if(hour != null && activeHours != null && !activeHours.contains(hour)) {
            score += 20;
            reasons.add("Transaction at unusual time for user");
        }

        return new FraudResult(score, reasons);
    }
}
