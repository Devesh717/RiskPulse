package com.cfs.fraud_service.rules;

import com.cfs.fraud_service.dto.request.FraudRequestDto;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class NewUserRule implements FraudRule{
    @Override
    public FraudResult evaluate(FraudRequestDto request) {

        List<String> reasons = new ArrayList<>();
        int score = 0;

        if(Boolean.TRUE.equals(request.getNewUser())) {
            score += 20;
            reasons.add("New user risk");

            if(request.getAmount() > 10000) {
                score += 30;
                reasons.add("High amount for new user");
            }
        }
        return new FraudResult(score, reasons);
    }
}
