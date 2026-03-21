package com.portfolio.cardtransactions.dto.response;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        String errorCode,
        UUID transactionId,
        List<FieldValidationError> fieldErrors
) {
}

