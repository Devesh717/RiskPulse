package com.cfs.fraud_service.service.implementation;

import com.cfs.fraud_service.dto.request.FraudRequestDto;
import com.cfs.fraud_service.dto.response.FraudResponseDto;
import com.cfs.fraud_service.rules.FraudResult;
import com.cfs.fraud_service.rules.FraudRule;
import com.cfs.fraud_service.service.FraudService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FraudServiceImpl implements FraudService{

    private final List<FraudRule> rules;

    @Override
    public FraudResponseDto evaluate(FraudRequestDto request) {
        int totalScore = 0;
        List<String> reasons = new ArrayList<>();


        for(FraudRule rule: rules) {
            FraudResult result = rule.evaluate(request);

            totalScore += result.getRiskScore();
            reasons.addAll(result.getReasons());
        }
        String decision = decide(totalScore);
        log.info("Fraud evaluation completed for userId={} with decision={} and riskScore={}",
                request.getUserId(), decision, totalScore);

        return new FraudResponseDto(
                decision,
                totalScore,
                reasons
        );
    }

    private String decide(int score) {

        if (score >= 80) {
            return "BLOCKED";
        } else if (score >= 40) {
            return "SUSPICIOUS";
        } else {
            return "SAFE";
        }
    }
}
