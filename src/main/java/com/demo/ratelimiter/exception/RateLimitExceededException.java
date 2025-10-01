package com.demo.ratelimiter.exception;

import lombok.Getter;

@Getter
public class RateLimitExceededException extends RuntimeException {

    private final long retryAfterSeconds;
    private final int remainingQuota;

    public RateLimitExceededException(String message, long retryAfterSeconds, int remainingQuota) {
        super(message);
        this.retryAfterSeconds = retryAfterSeconds;
        this.remainingQuota = remainingQuota;
    }
}
