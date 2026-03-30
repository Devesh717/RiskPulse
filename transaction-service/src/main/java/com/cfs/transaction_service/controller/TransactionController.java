package com.cfs.transaction_service.controller;

import com.cfs.transaction_service.dto.request.TransactionRequestDto;
import com.cfs.transaction_service.dto.response.TransactionResponseDto;
import com.cfs.transaction_service.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transaction-service")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping({"", "/"})
    public TransactionResponseDto createTransaction(@RequestBody TransactionRequestDto transactionRequestDto) {
        return transactionService.createTransaction(transactionRequestDto);
    }

    @GetMapping("/{id}")
    public TransactionResponseDto getTransaction(@PathVariable Long id) {
        return transactionService.getTransaction(id);
    }
}
