package com.cfs.transaction_service.service;

import com.cfs.transaction_service.dto.request.TransactionRequestDto;
import com.cfs.transaction_service.dto.response.TransactionResponseDto;

public interface TransactionService {

    TransactionResponseDto createTransaction(TransactionRequestDto request);

    TransactionResponseDto getTransaction(Long id);
}
