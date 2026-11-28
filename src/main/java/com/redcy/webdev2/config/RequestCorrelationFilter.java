package com.redcy.webdev2.config;

import java.io.IOException;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Attaches a safe per-request correlation ID (X-Request-Id) and logs structured diagnostics
 * without ever logging Authorization headers, session cookies, CSRF tokens, passwords, or request bodies.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestCorrelationFilter extends OncePerRequestFilter {

    public static final String REQUEST_ID_HEADER = "X-Request-Id";
    private static final Logger log = LoggerFactory.getLogger(RequestCorrelationFilter.class);

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String incoming = request.getHeader(REQUEST_ID_HEADER);
        String requestId = (incoming != null && incoming.matches("[A-Za-z0-9\\-]{8,64}"))
                ? incoming
                : UUID.randomUUID().toString();

        MDC.put("requestId", requestId);
        response.setHeader(REQUEST_ID_HEADER, requestId);

        long startNanos = System.nanoTime();
        try {
            filterChain.doFilter(request, response);
        } finally {
            long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
            String uri = request.getRequestURI();
            if (uri != null && uri.startsWith("/api/")) {
                log.info("requestId={} method={} path={} status={} durationMs={}",
                        requestId, request.getMethod(), uri, response.getStatus(), durationMs);
            }
            MDC.remove("requestId");
        }
    }
}
