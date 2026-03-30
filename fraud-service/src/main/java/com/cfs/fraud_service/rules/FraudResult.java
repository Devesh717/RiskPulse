package com.cfs.fraud_service.rules;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class FraudResult {
    private int riskScore;
    private List<String> reasons;
}
