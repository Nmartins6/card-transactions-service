package com.portfolio.cardtransactions.dto.response;

import com.portfolio.cardtransactions.domain.enums.TransactionStatus;
import com.portfolio.cardtransactions.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionAuthorizationResponse(
        UUID transactionId,
        String reference,
        TransactionStatus status,
        String message,
        BigDecimal amount,
        TransactionType transactionType,
        BigDecimal availableBalance,
        BigDecimal availableLimit,
        Instant createdAt
) {
}

