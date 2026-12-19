package com.devhub.myapp.trafficsentry.service;

import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
public class FixedWindowRateLimiter {

    private static final int MAX_REQUESTS_PER_WINDOW = 5;
    private static final long WINDOW_DURATION_MS = 60_000;

    private final ConcurrentMap<String, WindowData> requestCounts =
            new ConcurrentHashMap<>();

    private static class WindowData {
        int requestCount;
        long windowStartTime;

        WindowData(long windowStartTime) {
            this.requestCount = 0;
            this.windowStartTime = windowStartTime;
        }
    }

    public boolean isAllowed(String clientIp) {

        long currentTime = System.currentTimeMillis();

        WindowData window = requestCounts.compute(clientIp, (ip, data) -> {

            if (data == null ||
                currentTime - data.windowStartTime >= WINDOW_DURATION_MS) {

                data = new WindowData(currentTime);
            }

            data.requestCount++;

            return data;
        });

        return window.requestCount <= MAX_REQUESTS_PER_WINDOW;
    }
}