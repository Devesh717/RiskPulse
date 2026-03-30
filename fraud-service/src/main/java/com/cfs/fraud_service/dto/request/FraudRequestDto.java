package com.cfs.fraud_service.dto.request;

import lombok.Data;

import java.util.Set;

@Data
public class FraudRequestDto {

    private Long userId;
    private Double amount;

    private Double userAverageAmount;
    private Integer transactionsLastMinute;
    private Set<Integer> userActiveHours;
    private Integer recentFailures;
    private Boolean newUser;
    private Double maxAllowed;
    private Integer transactionHour;
}
