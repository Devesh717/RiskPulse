package com.cfs.fraud_service.rules;

import com.cfs.fraud_service.dto.request.FraudRequestDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AmountRule implements FraudRule{
    @Override
    public FraudResult evaluate(FraudRequestDto request) {
        int score = 0;
        List<String> reasons = new ArrayList<>();

        double deviation = request.getAmount()/ request.getUserAverageAmount();
        if(deviation > 10) {
            score += 50;
            reasons.add("Amount extremely higher than user average");
        } else if(deviation > 5) {
            score += 30;
            reasons.add("Amount significantly higher than user average");
        } else if(deviation > 3) {
            score += 15;
            reasons.add("Amount moderately higher than user average");
        }

        return new FraudResult(score, reasons);
    }
}
