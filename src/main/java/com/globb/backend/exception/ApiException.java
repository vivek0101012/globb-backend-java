package com.globb.backend.exception;

import org.springframework.http.HttpStatus;

/** Base type for all handled application errors; carries the HTTP status to respond with. */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
