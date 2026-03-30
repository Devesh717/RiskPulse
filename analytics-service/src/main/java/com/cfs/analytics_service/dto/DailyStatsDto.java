package com.cfs.analytics_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DailyStatsDto {

    private String date;
    private long count;
    private double totalAmount;
}
