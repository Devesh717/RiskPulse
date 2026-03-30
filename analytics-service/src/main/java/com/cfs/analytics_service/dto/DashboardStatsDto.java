package com.cfs.analytics_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DashboardStatsDto {

    private long totalTransactions;
    private double totalAmount;
    private long successCount;
    private long failedCount;
    private long flaggedCount;
}
