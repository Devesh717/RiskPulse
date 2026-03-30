package com.cfs.analytics_service.service.implementation;

import com.cfs.analytics_service.dto.DailyStatsDto;
import com.cfs.analytics_service.dto.DashboardStatsDto;
import com.cfs.analytics_service.dto.FraudStatsDto;
import com.cfs.analytics_service.repository.TransactionAnalyticsRepository;
import com.cfs.analytics_service.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    @Autowired
    private TransactionAnalyticsRepository repository;

    @Override
    public DashboardStatsDto getDashboardStats() {

        long total = repository.countTotalTransactions();
        double amount = repository.totalAmount() != null ? repository.totalAmount() : 0;

        long success = repository.successCount();
        long failed = repository.failedCount();
        long flagged = repository.flaggedCount();

        return new DashboardStatsDto(total, amount, success, failed, flagged);
    }

    @Override
    public FraudStatsDto getFraudStats() {

        long total = repository.countTotalTransactions();
        long flagged = repository.flaggedCount();

        double fraudRate = total == 0 ? 0 : ((double) flagged / total) * 100;

        return new FraudStatsDto(fraudRate, flagged);
    }

    @Override
    public List<DailyStatsDto> getDailyStats() {

        List<Object[]> results = repository.getDailyStats();

        return results.stream()
                .map(r -> new DailyStatsDto(
                        r[0].toString(),
                        (Long) r[1],
                        (Double) r[2]
                ))
                .toList();
    }
}
