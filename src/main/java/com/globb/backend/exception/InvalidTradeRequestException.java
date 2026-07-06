package com.globb.backend.exception;

import org.springframework.http.HttpStatus;

public class InvalidTradeRequestException extends ApiException {
    public InvalidTradeRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
