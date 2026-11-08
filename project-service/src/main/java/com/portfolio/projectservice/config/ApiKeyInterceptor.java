package com.portfolio.projectservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.cors.CorsUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Checks the X-API-KEY header on every /api/** request (except /api/health).
 *
 * - A known key lets the request through and records which client sent it
 *   in the request attribute "apiClient" (e.g. web-frontend, internal-services).
 * - A missing or unknown key is answered with 401 Unauthorized before the
 *   controller runs.
 *
 * CORS preflight (OPTIONS) requests carry no custom headers, so they are let through.
 */
public class ApiKeyInterceptor implements HandlerInterceptor {

    public static final String CLIENT_ATTRIBUTE = "apiClient";

    private static final Logger log = LoggerFactory.getLogger(ApiKeyInterceptor.class);

    private final ApiKeyProperties properties;
    private final ObjectMapper objectMapper;
    private final String serviceName;

    public ApiKeyInterceptor(ApiKeyProperties properties, ObjectMapper objectMapper, String serviceName) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.serviceName = serviceName;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {

        if (CorsUtils.isPreFlightRequest(request)) {
            return true;
        }

        String presentedKey = request.getHeader(properties.getHeaderName());
        String client = findClient(presentedKey);

        if (client != null) {
            request.setAttribute(CLIENT_ATTRIBUTE, client);
            return true;
        }

        String message = (presentedKey == null || presentedKey.isBlank())
                ? "Missing API key. Send it in the " + properties.getHeaderName() + " header."
                : "Invalid API key.";

        log.warn("Rejected {} {} - {}", request.getMethod(), request.getRequestURI(), message);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.UNAUTHORIZED.value());
        body.put("error", HttpStatus.UNAUTHORIZED.getReasonPhrase());
        body.put("message", message);
        body.put("service", serviceName);
        body.put("path", request.getRequestURI());

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getWriter(), body);
        return false;
    }

    /** Returns the client name for a valid key, or null. Uses a constant-time comparison. */
    private String findClient(String presentedKey) {
        if (presentedKey == null || presentedKey.isBlank()) {
            return null;
        }
        byte[] presented = presentedKey.trim().getBytes(StandardCharsets.UTF_8);
        for (Map.Entry<String, String> entry : properties.getApiKeys().entrySet()) {
            byte[] expected = entry.getValue().getBytes(StandardCharsets.UTF_8);
            if (MessageDigest.isEqual(presented, expected)) {
                return entry.getKey();
            }
        }
        return null;
    }
}
