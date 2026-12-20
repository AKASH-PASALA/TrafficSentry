package com.devhub.myapp.trafficsentry.service;

public class RedisRateLimiterUnavailableException
        extends RuntimeException {

    public RedisRateLimiterUnavailableException(
            String message,
            Throwable cause
    ) {
        super(message, cause);
    }
}