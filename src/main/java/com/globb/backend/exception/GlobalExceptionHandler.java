package com.globb.backend.exception;

import com.globb.backend.dto.response.ApiResult;
import com.globb.backend.dto.response.MessageResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Central error translation.
 *
 * The two families of endpoints in the original app used two different error
 * envelopes, and this preserves both so the untouched frontend keeps working:
 *   - /api/auth/**      -> plain {"message": "..."}
 *   - /api/data/**, /api/portfolio/** -> {"status": false, "message": "..."}
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String GENERIC_ERROR = "Something went wrong. Please try again.";

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<?> handleApiException(ApiException ex, HttpServletRequest request) {
        if (isPortfolioRoute(request)) {
            return ResponseEntity.status(ex.getStatus()).body(ApiResult.error(ex.getMessage()));
        }
        return ResponseEntity.status(ex.getStatus()).body(MessageResponse.of(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
            .findFirst()
            .map(FieldError::getDefaultMessage)
            .orElse("Invalid request.");

        if (isPortfolioRoute(request)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResult.error(message));
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(MessageResponse.of(message));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unhandled error on {} {}", request.getMethod(), request.getRequestURI(), ex);

        if (isPortfolioRoute(request)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResult.error(GENERIC_ERROR));
        }
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(MessageResponse.of(GENERIC_ERROR));
    }

    private boolean isPortfolioRoute(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.startsWith("/api/data/") || uri.startsWith("/api/portfolio/");
    }
}
