package com.devhub.myapp.trafficsentry.filter;

import com.devhub.myapp.trafficsentry.service.RedisRateLimiter;
import com.devhub.myapp.trafficsentry.service.RedisRateLimiterUnavailableException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RequestLoggingFilter implements Filter {

    private static final Logger logger =
            LoggerFactory.getLogger(RequestLoggingFilter.class);

    private final RedisRateLimiter rateLimiter;

    public RequestLoggingFilter(RedisRateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest httpRequest =
                (HttpServletRequest) request;

        HttpServletResponse httpResponse =
                (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();

        if (uri.startsWith("/actuator/health")
                || uri.startsWith("/v3/api-docs")
                || uri.startsWith("/swagger-ui")) {

            chain.doFilter(request, response);
            return;
        }

        String clientIp = httpRequest.getHeader("X-Forwarded-For");

        if (clientIp == null || clientIp.isBlank()) {
            clientIp = httpRequest.getRemoteAddr();
        } else {
            clientIp = clientIp.split(",")[0].trim();
        }

        String method = httpRequest.getMethod();

        logger.info(
                "Incoming request | IP={} | Method={} | URI={}",
                clientIp,
                method,
                uri
        );

        try {

            RedisRateLimiter.RateLimitDecision decision =
                    rateLimiter.checkRequest(clientIp);

            httpResponse.setHeader(
                    "X-RateLimit-Limit",
                    String.valueOf(decision.limit())
            );

            httpResponse.setHeader(
                    "X-RateLimit-Remaining",
                    String.valueOf(decision.remaining())
            );

            if (!decision.allowed()) {

                httpResponse.setHeader(
                        "Retry-After",
                        String.valueOf(decision.retryAfterSeconds())
                );

                httpResponse.setStatus(429);
                httpResponse.setContentType("application/json");

                httpResponse.getWriter().write(
                        "{\"status\":429,\"message\":\"Too many requests\"}"
                );

                logger.warn(
                        "Request rejected | IP={}",
                        clientIp
                );

                return;
            }

            chain.doFilter(request, response);

        } catch (RedisRateLimiterUnavailableException exception) {

            logger.error(
                    "Redis unavailable. Rejecting request.",
                    exception
            );

            httpResponse.setStatus(503);
            httpResponse.setContentType("application/json");

            httpResponse.getWriter().write(
                    "{\"status\":503,\"message\":\"Rate limiting service temporarily unavailable\"}"
            );
        }
    }
}