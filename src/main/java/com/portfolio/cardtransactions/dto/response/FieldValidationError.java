package com.portfolio.cardtransactions.dto.response;

public record FieldValidationError(
        String field,
        String message
) {
}

