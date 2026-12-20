package com.devhub.myapp.trafficsentry.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RedisRateLimiterIntegrationTest {

    @Autowired
    private RedisRateLimiter rateLimiter;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private final String testIp = "integration-test-client";

    @BeforeEach
    void clearRedis() {
        redisTemplate.delete(
                "trafficsentry:rate_limit:" + testIp
        );
    }

    @Test
    void shouldAllowFiveRequests() {

        for (int i = 0; i < 5; i++) {

            var decision = rateLimiter.checkRequest(testIp);

            assertTrue(decision.allowed());
        }
    }

    @Test
    void shouldRejectSixthRequest() {

        for (int i = 0; i < 5; i++) {
            rateLimiter.checkRequest(testIp);
        }

        var decision = rateLimiter.checkRequest(testIp);

        assertFalse(decision.allowed());
        assertEquals(0, decision.remaining());
    }

    @Test
    void shouldMaintainSeparateClientCounters() {

        var first = rateLimiter.checkRequest("client-one");
        var second = rateLimiter.checkRequest("client-two");

        assertEquals(4, first.remaining());
        assertEquals(4, second.remaining());
    }

    @Test
    void shouldSetExpirationOnRedisKey() {

        rateLimiter.checkRequest(testIp);

        Long ttl = redisTemplate.getExpire(
                "trafficsentry:rate_limit:" + testIp
        );

        assertNotNull(ttl);
        assertTrue(ttl > 0);
    }
}