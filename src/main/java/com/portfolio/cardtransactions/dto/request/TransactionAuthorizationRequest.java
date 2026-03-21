package com.portfolio.cardtransactions.dto.request;

import com.portfolio.cardtransactions.domain.enums.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.UUID;

public record TransactionAuthorizationRequest(
        @NotNull(message = "cardId is required")
        UUID cardId,

        @NotBlank(message = "reference is required")
        @Size(max = 60, message = "reference must have at most 60 characters")
        String reference,

        @NotBlank(message = "merchantName is required")
        @Size(max = 120, message = "merchantName must have at most 120 characters")
        String merchantName,

        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount must be greater than zero")
        @Digits(integer = 17, fraction = 2, message = "amount must have up to 2 decimal places")
        BigDecimal amount,

        @NotNull(message = "transactionType is required")
        TransactionType transactionType
) {
}

