package com.portfolio.cardtransactions.service.event;

import com.portfolio.cardtransactions.domain.enums.TransactionStatus;
import com.portfolio.cardtransactions.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.util.UUID;

public record TransactionEventPayload(
        UUID transactionId,
        UUID cardId,
        String reference,
        String merchantName,
        BigDecimal amount,
        TransactionType transactionType,
        TransactionStatus transactionStatus,
        String message,
        String failureReason
) {
}

