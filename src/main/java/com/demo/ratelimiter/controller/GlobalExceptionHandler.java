package com.demo.ratelimiter.controller;

import com.demo.ratelimiter.dto.ApiResponse;
import com.demo.ratelimiter.exception.RateLimitExceededException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<ApiResponse> handleRateLimitExceeded(RateLimitExceededException ex) {
        log.warn("Rate limit exceeded: {}", ex.getMessage());

        ApiResponse response = new ApiResponse(
            false,
            ex.getMessage(),
            Map.of(
                "retryAfterSeconds", ex.getRetryAfterSeconds(),
                "remainingQuota", ex.getRemainingQuota()
            ),
            System.currentTimeMillis()
        );

        return ResponseEntity
            .status(HttpStatus.TOO_MANY_REQUESTS)
            .header("Retry-After", String.valueOf(ex.getRetryAfterSeconds()))
            .header("X-RateLimit-Remaining", String.valueOf(ex.getRemainingQuota()))
            .body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse> handleGenericException(Exception ex) {
        log.error("Unexpected error: ", ex);

        ApiResponse response = ApiResponse.error("Internal server error: " + ex.getMessage());

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(response);
    }
}
