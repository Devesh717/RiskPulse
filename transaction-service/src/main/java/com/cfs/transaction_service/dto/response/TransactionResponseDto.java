package com.cfs.transaction_service.dto.response;

import com.cfs.transaction_service.status.TransactionStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponseDto {

    private Long id;
    private String transactionRef;
    private TransactionStatus status;
    private String message;
}
