package com.devhub.myapp.trafficsentry.service;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class FixedWindowRateLimiterTest {

    private final FixedWindowRateLimiter rateLimiter =
            new FixedWindowRateLimiter();

    @Test
    void shouldAllowFiveRequests() {

        String clientIp = "192.168.1.10";

        for (int i = 1; i <= 5; i++) {

            FixedWindowRateLimiter.RateLimitDecision decision =
                    rateLimiter.checkRequest(clientIp);

            assertTrue(decision.allowed());
        }
    }

    @Test
    void shouldRejectSixthRequest() {

        String clientIp = "192.168.1.20";

        for (int i = 1; i <= 5; i++) {
            rateLimiter.checkRequest(clientIp);
        }

        FixedWindowRateLimiter.RateLimitDecision decision =
                rateLimiter.checkRequest(clientIp);

        assertFalse(decision.allowed());
        assertEquals(0, decision.remaining());
    }

    @Test
    void shouldMaintainSeparateLimitsForDifferentClients() {

        var client1 = rateLimiter.checkRequest("192.168.1.30");
        var client2 = rateLimiter.checkRequest("192.168.1.40");

        assertTrue(client1.allowed());
        assertTrue(client2.allowed());

        assertEquals(4, client1.remaining());
        assertEquals(4, client2.remaining());
    }

    @Test
    void shouldReturnCorrectRateLimit() {

        var decision = rateLimiter.checkRequest("192.168.1.50");

        assertEquals(5, decision.limit());
        assertEquals(4, decision.remaining());
    }
    @Test
    void shouldHandleConcurrentRequestsCorrectly() throws Exception {

        String clientIp = "192.168.1.60";

        int totalRequests = 100;

        ExecutorService executor = Executors.newFixedThreadPool(10);

        List<Future<Boolean>> results = new ArrayList<>();

            try {

                // Submit 100 requests using 10 threads
                        for (int i = 0; i < totalRequests; i++) {

                                    Future<Boolean> result = executor.submit(() -> {

                                FixedWindowRateLimiter.RateLimitDecision decision =
                                            rateLimiter.checkRequest(clientIp);

                                    return decision.allowed();
                                });

                            results.add(result);
                        }

            int allowedRequests = 0;
            int rejectedRequests = 0;

            // Collect results
            for (Future<Boolean> result : results) {

                if (result.get()) {
                    allowedRequests++;
                } else {
                    rejectedRequests++;
                }
            }

            // Verify results
            assertEquals(5, allowedRequests);
            assertEquals(95, rejectedRequests);

        } finally {

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
    }
}
}