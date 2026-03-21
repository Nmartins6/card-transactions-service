package com.portfolio.cardtransactions.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class BusinessException extends RuntimeException {

    private final String errorCode;
    private final HttpStatus status;
    private final UUID transactionId;

    public BusinessException(String errorCode, String message, HttpStatus status, UUID transactionId) {
        super(message);
        this.errorCode = errorCode;
        this.status = status;
        this.transactionId = transactionId;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public UUID getTransactionId() {
        return transactionId;
    }
}

