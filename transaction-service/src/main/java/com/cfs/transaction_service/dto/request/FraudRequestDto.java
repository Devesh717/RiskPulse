package com.cfs.transaction_service.dto.request;

import lombok.Data;

import java.util.Set;

@Data
public class FraudRequestDto {

    private Long userId;
    private Double amount;

    private Double userAverageAmount;
    private Integer transactionsLastMinute;
    private Integer recentFailures;
    private Boolean newUser;
    private Double maxAllowed;
    private Integer transactionHour;

    private Set<Integer> userActiveHours;
}
