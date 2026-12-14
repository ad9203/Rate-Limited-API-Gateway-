package com.gateway.ratelimiter.authentication;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private final ApiKeyService apiKeyService;

    public ApiKeyAuthFilter(ApiKeyService apiKeyService) {
        this.apiKeyService = apiKeyService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        // Apply authentication only to proxy requests
        if (!request.getRequestURI().startsWith("/proxy/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extract API key from request header
        String apiKey = request.getHeader("X-API-Key");

        // Validate API key
        String clientId = apiKeyService
                .getClientId(apiKey)
                .orElse(null);

        if (clientId == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("text/plain");
            response.getWriter().write("Invalid or missing API key");
            return;
        }

        // Store authenticated client ID for later use
        request.setAttribute("clientId", clientId);

        // Continue to the next filter/controller
        filterChain.doFilter(request, response);
    }
}