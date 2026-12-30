package com.wu.controller;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    private final JdbcTemplate jdbc;
    private final String revision;
    private final boolean aiConfigured;

    public HealthController(JdbcTemplate jdbc, @Value("${ledger.revision:local}") String revision,
                            @Value("${ledger.ai.endpoint}") String endpoint,
                            @Value("${ledger.ai.limit}") int limit) {
        this.jdbc = jdbc;
        this.revision = revision;
        this.aiConfigured = !endpoint.isBlank() && limit > 0;
    }

    @GetMapping("/api/health")
    public Map<String, Object> health() {
        jdbc.queryForObject("SELECT 1", Integer.class);
        return Map.of("status", "UP", "revision", revision, "aiConfigured", aiConfigured);
    }
}
