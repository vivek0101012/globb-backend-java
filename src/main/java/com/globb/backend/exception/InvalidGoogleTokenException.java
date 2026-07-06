package com.globb.backend.exception;

import org.springframework.http.HttpStatus;

public class InvalidGoogleTokenException extends ApiException {
    public InvalidGoogleTokenException() {
        super(HttpStatus.UNAUTHORIZED, "Could not verify your Google account.");
    }
}
