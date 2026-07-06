package com.globb.backend.exception;

import org.springframework.http.HttpStatus;

public class InsufficientBalanceException extends ApiException {
    public InsufficientBalanceException() {
        super(HttpStatus.BAD_REQUEST, "Insufficient balance.");
    }
}
