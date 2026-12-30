package com.wu.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Clock;
import org.springframework.context.annotation.Profile;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** A small shared write budget for the public, single-instance sandbox. */
@Component
@Profile("cloud")
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
class CloudRequestLimit extends OncePerRequestFilter {
    private final Clock clock;
    private long minute;
    private int writes;
    private int auth;

    CloudRequestLimit(Clock clock) {
        this.clock = clock;
    }

    private synchronized boolean allow(boolean isAuth) {
        long now = clock.millis() / 60_000;
        if (minute != now) {
            minute = now;
            auth = 0;
            writes = 0;
        }
        if (isAuth && ++auth > 36) {
            return false;
        }
        return ++writes <= 150;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if ("POST".equals(request.getMethod())) {
            if (request.getContentLengthLong() > 8192 || request.getHeader("Transfer-Encoding") != null) {
                response.setStatus(413);
                return;
            }
            if (!allow(request.getRequestURI().startsWith("/api/auth/"))) {
                response.setStatus(429);
                response.setHeader("Retry-After", "60");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
