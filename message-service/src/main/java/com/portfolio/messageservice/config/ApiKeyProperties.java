package com.portfolio.messageservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * API keys this service accepts, read from application.properties:
 *
 *   portfolio.security.header-name=X-API-KEY
 *   portfolio.security.api-keys.web-frontend=spp_web_...
 *   portfolio.security.api-keys.internal-services=spp_int_...
 *
 * The map key is the client name (who is calling), the value is the secret key.
 */
@ConfigurationProperties(prefix = "portfolio.security")
public class ApiKeyProperties {

    private String headerName = "X-API-KEY";

    private Map<String, String> apiKeys = new LinkedHashMap<>();

    public String getHeaderName() { return headerName; }
    public void setHeaderName(String headerName) { this.headerName = headerName; }

    public Map<String, String> getApiKeys() { return apiKeys; }
    public void setApiKeys(Map<String, String> apiKeys) { this.apiKeys = apiKeys; }
}
