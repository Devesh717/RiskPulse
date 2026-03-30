package com.cfs.transaction_service.service.implementation;

import com.cfs.transaction_service.client.AlertClient;
import com.cfs.transaction_service.client.FraudClient;
import com.cfs.transaction_service.dto.request.AlertRequestDto;
import com.cfs.transaction_service.dto.request.FraudRequestDto;
import com.cfs.transaction_service.dto.request.TransactionRequestDto;
import com.cfs.transaction_service.dto.response.FraudResponseDto;
import com.cfs.transaction_service.dto.response.TransactionResponseDto;
import com.cfs.transaction_service.entity.Transaction;
import com.cfs.transaction_service.repository.TransactionRepository;
import com.cfs.transaction_service.service.TransactionService;
import com.cfs.transaction_service.status.TransactionStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final FraudClient fraudClient;
    private final AlertClient alertClient;

    @Override
    public TransactionResponseDto createTransaction(TransactionRequestDto request) {
        log.info("Processing transactionRef={}, userId={}, amount={}",
                request.getTransactionRef(), request.getUserId(), request.getAmount());

        Optional<Transaction> existing =
                transactionRepository.findByTransactionRef(request.getTransactionRef());

        if (existing.isPresent()) {
            log.info("Duplicate transaction detected for transactionRef={}", request.getTransactionRef());
            return mapToResponse(existing.get(), "Duplicate transaction - returning existing");
        }

        Transaction transaction = Transaction.builder()
                .transactionRef(request.getTransactionRef())
                .userId(request.getUserId())
                .amount(request.getAmount())
                .status(TransactionStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        transactionRepository.save(transaction);

        String decision;

        try {
            FraudRequestDto fraudRequest = buildFraudRequest(request);
            log.info("Calling fraud-service for transactionRef={}", request.getTransactionRef());
            FraudResponseDto fraudResponse = fraudClient.evaluate(fraudRequest);

            decision = fraudResponse.getDecision();
            log.info("fraud-service decision for transactionRef={} is {}", request.getTransactionRef(), decision);

        } catch (Exception e) {
            log.error("fraud-service call failed for transactionRef={}", request.getTransactionRef(), e);
            decision = "SUSPICIOUS";
        }

        TransactionStatus finalStatus = mapDecision(decision);

        transaction.setStatus(finalStatus);
        transaction.setUpdatedAt(LocalDateTime.now());

        transactionRepository.save(transaction);

        if (finalStatus == TransactionStatus.FLAGGED ||
                finalStatus == TransactionStatus.FAILED) {

            AlertRequestDto alert = new AlertRequestDto();
            alert.setTransactionId(transaction.getId());
            alert.setUserId(transaction.getUserId());
            alert.setType(finalStatus.name());
            alert.setMessage("Transaction marked as " + finalStatus);

            try {
                log.info("Calling alert-service for transactionId={}, status={}",
                        transaction.getId(), finalStatus);
                alertClient.sendAlert(alert);
            } catch (Exception e) {
                log.error("alert-service call failed for transactionId={}", transaction.getId(), e);
            }
        }

        log.info("Completed transactionRef={} with finalStatus={}",
                request.getTransactionRef(), finalStatus);
        return mapToResponse(transaction, "Transaction processed");
    }

    @Override
    public TransactionResponseDto getTransaction(Long id) {

        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction Not Found"));

        return mapToResponse(transaction, "Fetched Successfully");
    }


    private TransactionResponseDto mapToResponse(Transaction transaction, String message) {
        return TransactionResponseDto.builder()
                .id(transaction.getId())
                .transactionRef(transaction.getTransactionRef())
                .status(transaction.getStatus())
                .message(message)
                .build();
    }

    private FraudRequestDto buildFraudRequest(TransactionRequestDto request) {

        FraudRequestDto dto = new FraudRequestDto();

        dto.setUserId(request.getUserId());
        dto.setAmount(request.getAmount());

        dto.setUserAverageAmount(500.0);
        dto.setTransactionsLastMinute(2);
        dto.setRecentFailures(1);
        dto.setNewUser(false);
        dto.setMaxAllowed(50000.0);
        dto.setTransactionHour(LocalDateTime.now().getHour());
        dto.setUserActiveHours(Set.of(9, 10, 11, 12, 13, 18, 19));

        return dto;
    }

    private TransactionStatus mapDecision(String decision) {
        return switch (decision) {
            case "SAFE" -> TransactionStatus.SUCCESS;
            case "SUSPICIOUS" -> TransactionStatus.FLAGGED;
            case "BLOCKED" -> TransactionStatus.FAILED;
            default -> TransactionStatus.FAILED;
        };
    }
}
