package com.devhub.myapp.trafficsentry.filter;

import com.devhub.myapp.trafficsentry.service.FixedWindowRateLimiter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import org.springframework.stereotype.Component;

@Component
public class RequestLoggingFilter implements Filter {

    private final FixedWindowRateLimiter rateLimiter;

    public RequestLoggingFilter(FixedWindowRateLimiter rateLimiter) {
        this.rateLimiter = rateLimiter;
    }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String address = httpRequest.getRemoteAddr();
        String method = httpRequest.getMethod();
        String uri = httpRequest.getRequestURI();

        System.out.println("Incoming request from " + address + ": " + method + " " + uri);

        FixedWindowRateLimiter.RateLimitDecision decision =
                rateLimiter.checkRequest(address);

        // Rate limit headers
        httpResponse.setHeader(
                "X-RateLimit-Limit",
                String.valueOf(decision.limit())
        );

        httpResponse.setHeader(
                "X-RateLimit-Remaining",
                String.valueOf(decision.remaining())
        );

        if (!decision.allowed()) {

            System.out.println("REQUEST REJECTED: Rate limit exceeded!");

            httpResponse.setHeader(
                    "Retry-After",
                    String.valueOf(decision.retryAfterSeconds())
            );

            httpResponse.setStatus(429);
            httpResponse.setContentType("application/json");
            httpResponse.setCharacterEncoding("UTF-8");

            httpResponse.getWriter().write(
                    "{\"status\":429,\"message\":\"Too many requests. Please try again later.\"}"
            );

            return;
        }

        System.out.println("REQUEST ALLOWED");

        chain.doFilter(request, response);
    }
}