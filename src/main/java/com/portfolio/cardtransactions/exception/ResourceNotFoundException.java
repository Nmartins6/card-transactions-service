package com.portfolio.cardtransactions.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, String identifier) {
        super(resourceName + " not found for identifier: " + identifier);
    }
}

