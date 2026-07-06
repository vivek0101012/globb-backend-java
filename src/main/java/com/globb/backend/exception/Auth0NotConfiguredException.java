package com.globb.backend.exception;

import org.springframework.http.HttpStatus;

public class Auth0NotConfiguredException extends ApiException {
    public Auth0NotConfiguredException() {
        super(HttpStatus.INTERNAL_SERVER_ERROR, "Google sign-in is not configured yet.");
    }
}
