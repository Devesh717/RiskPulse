package com.cfs.analytics_service.controller;

import com.cfs.analytics_service.dto.DailyStatsDto;
import com.cfs.analytics_service.dto.DashboardStatsDto;
import com.cfs.analytics_service.dto.FraudStatsDto;
import com.cfs.analytics_service.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService service;

    @GetMapping("/dashboard")
    public DashboardStatsDto getDashboard() {
        return service.getDashboardStats();
    }

    @GetMapping("/fraud")
    public FraudStatsDto getFraudStats() {
        return service.getFraudStats();
    }

    @GetMapping("/daily")
    public List<DailyStatsDto> getDailyStats() {
        return service.getDailyStats();
    }
}
