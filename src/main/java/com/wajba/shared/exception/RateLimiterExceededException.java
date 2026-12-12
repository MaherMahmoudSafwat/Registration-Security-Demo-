package com.wajba.shared.exception;

public class RateLimiterExceededException extends RuntimeException {
    public RateLimiterExceededException(String message) {
        super(message);
    }
}
