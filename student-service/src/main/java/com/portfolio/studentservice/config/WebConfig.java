package com.portfolio.studentservice.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web configuration shared by every endpoint of this service.
 *
 * CORS is configured here (instead of @CrossOrigin on each controller) so that
 * the 401 response written by ApiKeyInterceptor also carries the CORS headers,
 * which lets the React app read the error instead of seeing "Failed to fetch".
 */
@Configuration
@EnableConfigurationProperties(ApiKeyProperties.class)
public class WebConfig implements WebMvcConfigurer {

    private final ApiKeyProperties apiKeyProperties;
    private final ObjectMapper objectMapper;
    private final String serviceName;
    private final String[] allowedOrigins;

    public WebConfig(ApiKeyProperties apiKeyProperties,
                     ObjectMapper objectMapper,
                     @Value("${spring.application.name}") String serviceName,
                     @Value("${portfolio.cors.allowed-origins}") String[] allowedOrigins) {
        this.apiKeyProperties = apiKeyProperties;
        this.objectMapper = objectMapper;
        this.serviceName = serviceName;
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .exposedHeaders("X-Served-By");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ApiKeyInterceptor(apiKeyProperties, objectMapper, serviceName))
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/health");
    }
}
