package com.globb.backend.exception;

import org.springframework.http.HttpStatus;

public class InsufficientSharesException extends ApiException {
    public InsufficientSharesException() {
        super(HttpStatus.BAD_REQUEST, "Insufficient shares to sell.");
    }
}
