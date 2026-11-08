package com.portfolio.messageservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GET /api/health - public (no API key needed).
 * Tells the caller which service answered, on which port, and which database it owns.
 * The frontend's system map polls this on every service.
 */
@RestController
public class HealthController {

    private final DataSource dataSource;
    private final JdbcTemplate jdbcTemplate;
    private final String serviceName;
    private final int port;
    private final String mainTable;
    private final Instant startedAt = Instant.now();

    public HealthController(DataSource dataSource,
                            JdbcTemplate jdbcTemplate,
                            @Value("${spring.application.name}") String serviceName,
                            @Value("${server.port}") int port,
                            @Value("${portfolio.health.main-table}") String mainTable) {
        this.dataSource = dataSource;
        this.jdbcTemplate = jdbcTemplate;
        this.serviceName = serviceName;
        this.port = port;
        this.mainTable = mainTable;
    }

    @GetMapping("/api/health")
    public Map<String, Object> health() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("service", serviceName);
        body.put("port", port);

        Map<String, Object> database = new LinkedHashMap<>();
        boolean databaseUp;
        try (Connection connection = dataSource.getConnection()) {
            DatabaseMetaData meta = connection.getMetaData();
            database.put("product", meta.getDatabaseProductName());
            database.put("url", meta.getURL());
            database.put("table", mainTable);
            database.put("rows", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + mainTable, Long.class));
            databaseUp = true;
        } catch (Exception ex) {
            database.put("product", "unreachable");
            database.put("error", ex.getMessage());
            databaseUp = false;
        }

        body.put("status", databaseUp ? "UP" : "DEGRADED");
        body.put("database", database);
        body.put("startedAt", startedAt.toString());
        body.put("uptimeSeconds", Duration.between(startedAt, Instant.now()).getSeconds());
        body.put("apiKeyHeader", "X-API-KEY");
        return body;
    }
}
