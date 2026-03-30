package com.cfs.analytics_service.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    private Long id;

    private Long userId;
    private Double amount;
    private String status;

    private LocalDateTime createdAt;
}
