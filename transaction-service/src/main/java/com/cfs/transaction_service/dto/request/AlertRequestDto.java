package com.cfs.transaction_service.dto.request;

import lombok.Data;

@Data
public class AlertRequestDto {

    private Long transactionId;
    private Long userId;

    private String type;
    private String message;
}
