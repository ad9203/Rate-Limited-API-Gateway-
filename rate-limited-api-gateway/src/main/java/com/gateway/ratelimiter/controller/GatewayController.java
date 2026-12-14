
package com.gateway.ratelimiter.controller;

import jakarta.servlet.http.HttpServletRequest;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.http.HttpStatus;

import com.gateway.ratelimiter.ratelimit.FixedWindowRateLimiter;
import com.gateway.ratelimiter.ratelimit.RateLimitResult;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.Set;

@RestController
public class GatewayController {

    private final RestClient restClient;
    
    private final FixedWindowRateLimiter rateLimiter;

    @Value("${gateway.backend.base-url}")
    private String backendBaseUrl;

    private static final String PROXY_PREFIX = "/proxy";

    private static final Set<String> HOP_BY_HOP_HEADERS = Set.of(
            "host",
            "connection",
            "keep-alive",
            "proxy-authenticate",
            "proxy-authorization",
            "te",
            "trailer",
            "transfer-encoding",
            "upgrade",
            "content-length"
    );

    public GatewayController(RestClient restClient, FixedWindowRateLimiter rateLimiter) {
        this.restClient = restClient;
        this.rateLimiter = rateLimiter;
    }

    @GetMapping("/api/gateway/health")
    public String healthCheck() {
        return "API Gateway is running successfully!";
    }

    @RequestMapping("/proxy/**")
    public ResponseEntity<byte[]> forwardRequest(
            HttpServletRequest request) throws IOException {
    	
    	String clientId = (String) request.getAttribute("clientId");

    	RateLimitResult limitResult =
    	        rateLimiter.checkLimit(clientId);

    	if (!limitResult.allowed()) {

    	    HttpHeaders headers = new HttpHeaders();

    	    addRateLimitHeaders(headers, limitResult);

    	    return ResponseEntity
    	            .status(HttpStatus.TOO_MANY_REQUESTS)
    	            .headers(headers)
    	            .body(
    	                "Rate limit exceeded. Try again later."
    	                .getBytes(StandardCharsets.UTF_8)
    	            );
    	}
    	

        // Step 1: Get the HTTP method
        HttpMethod method = HttpMethod.valueOf(request.getMethod());

        // Step 2: Extract the original request path
        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        // Remove /proxy prefix
        path = path.substring(PROXY_PREFIX.length());

        if (path.isEmpty()) {
            path = "/";
        }

        // Step 3: Extract query parameters
        String query = request.getQueryString();

        String targetUrl = backendBaseUrl + path;

        if (query != null && !query.isEmpty()) {
            targetUrl += "?" + query;
        }

        URI targetUri = URI.create(targetUrl);

        // Step 4: Read the incoming request body
        byte[] requestBody = request.getInputStream().readAllBytes();

        try {

        	// Step 5: Prepare outgoing request
        	var outgoingRequest = restClient
        	        .method(method)
        	        .uri(targetUri)
        	        .headers(headers -> copyRequestHeaders(
        	                request, headers
        	        ));

        	// Step 6: Attach body only if it exists
        	if (requestBody.length > 0) {
        	    outgoingRequest.body(requestBody);
        	}

        	// Step 7: Forward request and handle response
        	return outgoingRequest.exchange((clientRequest, clientResponse) -> {

        	    HttpHeaders responseHeaders = new HttpHeaders();

        	    clientResponse.getHeaders()
        	            .forEach((name, values) -> {

        	                if (!isHopByHopHeader(name)) {
        	                    responseHeaders.put(name, values);
        	                }

        	            });
        	    addRateLimitHeaders(responseHeaders, limitResult);

        	    byte[] responseBody =
        	            clientResponse.getBody().readAllBytes();

        	    return ResponseEntity
        	            .status(clientResponse.getStatusCode())
        	            .headers(responseHeaders)
        	            .body(responseBody);

        	});


        } catch (ResourceAccessException exception) {
        	
            HttpHeaders errorHeaders = new HttpHeaders();

            addRateLimitHeaders(errorHeaders, limitResult);

            // Backend is unavailable or connection failed
            return ResponseEntity
                    .status(HttpStatus.BAD_GATEWAY)
                    .headers(errorHeaders)
                    .body("Backend service is unavailable"
                            .getBytes(StandardCharsets.UTF_8)
                          );
        }
    }

    private void copyRequestHeaders(
            HttpServletRequest request,
            HttpHeaders targetHeaders) {

        Enumeration<String> headerNames =
                request.getHeaderNames();

        if (headerNames == null) {
            return;
        }

        while (headerNames.hasMoreElements()) {

            String headerName = headerNames.nextElement();

            if (isHopByHopHeader(headerName)) {
                continue;
            }

            Enumeration<String> values =
                    request.getHeaders(headerName);

            while (values.hasMoreElements()) {

                targetHeaders.add(
                        headerName,
                        values.nextElement()
                );
 
            }
        }
    }

    private boolean isHopByHopHeader(String headerName) {

        return HOP_BY_HOP_HEADERS.contains(
                headerName.toLowerCase()
        );
    }
    
    private void addRateLimitHeaders(
            HttpHeaders headers,
            RateLimitResult result) {

        headers.set(
                "X-RateLimit-Limit",
                String.valueOf(result.limit())
        );

        headers.set(
                "X-RateLimit-Remaining",
                String.valueOf(result.remaining())
        );

        headers.set(
                "X-RateLimit-Reset",
                String.valueOf(result.resetTimeEpochSeconds())
        );

        if (!result.allowed()) {

            headers.set(
                    "Retry-After",
                    String.valueOf(result.retryAfterSeconds())
            );
        }
    }
}
