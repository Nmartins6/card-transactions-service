package com.portfolio.cardtransactions.dto.response;

import com.portfolio.cardtransactions.domain.enums.TransactionStatus;
import com.portfolio.cardtransactions.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionDetailsResponse(
        UUID id,
        UUID cardId,
        String cardNumberMask,
        UUID accountId,
        String reference,
        String merchantName,
        BigDecimal amount,
        TransactionType transactionType,
        TransactionStatus transactionStatus,
        String failureReason,
        Instant createdAt
) {
}

