package com.cfs.analytics_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FraudStatsDto {

    private double fraudRate;
    private long flaggedTransactions;
}
