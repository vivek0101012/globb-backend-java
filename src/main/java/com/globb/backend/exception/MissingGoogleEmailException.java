package com.globb.backend.exception;

import org.springframework.http.HttpStatus;

public class MissingGoogleEmailException extends ApiException {
    public MissingGoogleEmailException() {
        super(HttpStatus.BAD_REQUEST, "Your Google account has no email address to sign in with.");
    }
}
