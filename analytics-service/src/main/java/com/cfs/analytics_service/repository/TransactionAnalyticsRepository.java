package com.cfs.analytics_service.repository;

import com.cfs.analytics_service.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionAnalyticsRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT COUNT(t) FROM Transaction t")
    long countTotalTransactions();

    @Query("SELECT SUM(t.amount) FROM Transaction t")
    Double totalAmount();

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.status = 'SUCCESS'")
    long successCount();

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.status = 'FAILED'")
    long failedCount();

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.status = 'FLAGGED'")
    long flaggedCount();

    @Query("""
        SELECT DATE(t.createdAt), COUNT(t), SUM(t.amount)
        FROM Transaction t
        GROUP BY DATE(t.createdAt)
        ORDER BY DATE(t.createdAt)
    """)
    List<Object[]> getDailyStats();
}
