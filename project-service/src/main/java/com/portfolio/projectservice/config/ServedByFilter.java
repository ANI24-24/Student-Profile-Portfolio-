package com.portfolio.projectservice.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Adds "X-Served-By: <service>:<port>" to every response, so the browser
 * (and the frontend's request log) can see which server answered.
 */
@Component
public class ServedByFilter extends OncePerRequestFilter {

    private final String servedBy;

    public ServedByFilter(@Value("${spring.application.name}") String serviceName,
                          @Value("${server.port}") int port) {
        this.servedBy = serviceName + ":" + port;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        response.setHeader("X-Served-By", servedBy);
        filterChain.doFilter(request, response);
    }
}
