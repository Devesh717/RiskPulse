package com.cfs.analytics_service.service;

import com.cfs.analytics_service.dto.DailyStatsDto;
import com.cfs.analytics_service.dto.DashboardStatsDto;
import com.cfs.analytics_service.dto.FraudStatsDto;

import java.util.List;

public interface AnalyticsService {

    DashboardStatsDto getDashboardStats();

    FraudStatsDto getFraudStats();

    List<DailyStatsDto> getDailyStats();
}
