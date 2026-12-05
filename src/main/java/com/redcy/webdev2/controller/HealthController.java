package com.redcy.webdev2.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Minimal release health/readiness check (Week 17 / F5).
 * Confirms application startup and database connectivity via SELECT 1
 * without exposing JDBC URLs, credentials, stack traces, or internal actuator endpoints.
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;

    public HealthController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        try {
            Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            boolean dbUp = result != null && result == 1;
            if (dbUp) {
                return ResponseEntity.ok(Map.of(
                        "status", "UP",
                        "database", "UP",
                        "timestamp", LocalDateTime.now().toString()
                ));
            }
        } catch (Exception ignored) {
            // Do not leak database details or exception internals
        }
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "status", "DEGRADED",
                "database", "DOWN",
                "timestamp", LocalDateTime.now().toString()
        ));
    }
}
