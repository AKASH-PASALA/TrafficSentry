package com.devhub.myapp.trafficsentry.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class FixedWindowRateLimiter {

    private static final int MAX_REQUESTS_PER_WINDOW = 5;
    private static final long WINDOW_DURATION_NANOS = 60_000_000_000L;

    private final ConcurrentMap<String, WindowData> requestCounts =
            new ConcurrentHashMap<>();

    private record WindowData(
            int requestCount,
            long windowStartTime
    ) {}

    public record RateLimitDecision(
            boolean allowed,
            int limit,
            int remaining,
            long retryAfterSeconds
    ) {}

    public RateLimitDecision checkRequest(String clientIp) {

        long currentTime = System.nanoTime();

        WindowData window = requestCounts.compute(clientIp, (ip, data) -> {

            if (data == null ||
                    currentTime - data.windowStartTime() >= WINDOW_DURATION_NANOS) {

                return new WindowData(1, currentTime);
            }

            return new WindowData(
                    data.requestCount() + 1,
                    data.windowStartTime()
            );
        });

        long elapsed = currentTime - window.windowStartTime();

        long remainingNanos = Math.max(
                0,
                WINDOW_DURATION_NANOS - elapsed
        );

        long retryAfter = (remainingNanos + 999_999_999L) / 1_000_000_000L;

        int remaining = Math.max(
                0,
                MAX_REQUESTS_PER_WINDOW - window.requestCount()
        );

        boolean allowed = window.requestCount() <= MAX_REQUESTS_PER_WINDOW;

        return new RateLimitDecision(
                allowed,
                MAX_REQUESTS_PER_WINDOW,
                remaining,
                retryAfter
        );
    }
}