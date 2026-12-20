package com.devhub.myapp.trafficsentry.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class RedisRateLimiter {

    private final StringRedisTemplate redisTemplate;

    private final int maxRequests;
    private final long windowDurationMillis;

    private static final String KEY_PREFIX =
            "trafficsentry:rate_limit:";

    private static final DefaultRedisScript<String> SCRIPT;

    static {
        SCRIPT = new DefaultRedisScript<>();

        SCRIPT.setScriptText("""
                local count = redis.call('INCR', KEYS[1])

                if count == 1 then
                    redis.call('PEXPIRE', KEYS[1], ARGV[1])
                end

                local ttl = redis.call('PTTL', KEYS[1])

                return tostring(count) .. ':' .. tostring(ttl)
                """);

        SCRIPT.setResultType(String.class);
    }

    public RedisRateLimiter(
            StringRedisTemplate redisTemplate,
            @Value("${traffic-sentry.rate-limit.max-requests:5}")
            int maxRequests,
            @Value("${traffic-sentry.rate-limit.window-seconds:60}")
            long windowSeconds
    ) {
        if (maxRequests <= 0 || windowSeconds <= 0) {
            throw new IllegalArgumentException(
                    "Rate limit values must be positive"
            );
        }

        this.redisTemplate = redisTemplate;
        this.maxRequests = maxRequests;
        this.windowDurationMillis = Math.multiplyExact(
                windowSeconds,
                1000L
        );
    }

    public record RateLimitDecision(
            boolean allowed,
            int limit,
            int remaining,
            long retryAfterSeconds
    ) {}

    public RateLimitDecision checkRequest(String clientIp) {

        String key = KEY_PREFIX + clientIp;

        try {

            String result = redisTemplate.execute(
                    SCRIPT,
                    Collections.singletonList(key),
                    String.valueOf(windowDurationMillis)
            );

            if (result == null) {
                throw new IllegalStateException(
                        "Redis returned an empty result"
                );
            }

            String[] values = result.split(":");

            long count = Long.parseLong(values[0]);
            long ttl = Long.parseLong(values[1]);

            int remaining = Math.max(
                    0,
                    maxRequests - (int) Math.min(
                            count,
                            Integer.MAX_VALUE
                    )
            );

            long retryAfter = Math.max(
                    0,
                    (ttl + 999) / 1000
            );

            return new RateLimitDecision(
                    count <= maxRequests,
                    maxRequests,
                    remaining,
                    retryAfter
            );

        } catch (DataAccessException exception) {

            throw new RedisRateLimiterUnavailableException(
                    "Unable to communicate with Redis",
                    exception
            );
        }
    }
}