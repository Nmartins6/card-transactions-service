package com.portfolio.cardtransactions.dto.response;

import com.portfolio.cardtransactions.domain.enums.TransactionStatus;
import com.portfolio.cardtransactions.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionSummaryResponse(
        UUID id,
        String reference,
        String merchantName,
        BigDecimal amount,
        TransactionType transactionType,
        TransactionStatus transactionStatus,
        Instant createdAt
) {
}

