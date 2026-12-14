
package com.gateway.ratelimiter.controller;

import java.time.Duration;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.gateway.ratelimiter.authentication.AdminTokenService;
import com.gateway.ratelimiter.authentication.ApiKeyService;

@RestController
@RequestMapping("/api/keys")
public class ApiKeyController {

    private final ApiKeyService apiKeyService;
    private final AdminTokenService adminTokenService;

    public ApiKeyController(ApiKeyService apiKeyService,AdminTokenService adminTokenService) {
        this.apiKeyService = apiKeyService;
        this.adminTokenService = adminTokenService;
    }

    // Generate a new API key
    @PostMapping
    public ResponseEntity<Map<String, String>> createApiKey(
            @RequestHeader("X-Admin-Token") String adminToken,
            @RequestBody Map<String, String> request) {

        if (!adminTokenService.isValid(adminToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        String clientId = request.get("clientId");

        String apiKey = apiKeyService.createApiKey(clientId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "clientId", clientId,
                        "apiKey", apiKey
                ));
    }

    // Revoke an existing API key
    @DeleteMapping
    public ResponseEntity<Void> revokeApiKey(
            @RequestHeader("X-Admin-Token") String adminToken,
            @RequestHeader("X-API-Key") String apiKey) {

        if (!adminTokenService.isValid(adminToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .build();
        }

        boolean revoked = apiKeyService.revokeApiKey(apiKey);

        if (!revoked) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}






