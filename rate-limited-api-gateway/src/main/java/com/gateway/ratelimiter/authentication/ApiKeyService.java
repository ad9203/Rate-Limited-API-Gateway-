
package com.gateway.ratelimiter.authentication;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class ApiKeyService {

    private static final Duration DEFAULT_VALIDITY =
            Duration.ofDays(30);

    private final ApiKeyGenerator apiKeyGenerator;
    private final ApiKeyHasher apiKeyHasher;

    // Stores hashed API key -> API key details
    private final ConcurrentHashMap<String, ApiKeyRecord> apiKeys =
            new ConcurrentHashMap<>();

    public ApiKeyService(
            ApiKeyGenerator apiKeyGenerator,
            ApiKeyHasher apiKeyHasher) {

        this.apiKeyGenerator = apiKeyGenerator;
        this.apiKeyHasher = apiKeyHasher;
    }

    // Create an API key with default validity
    public String createApiKey(String clientId) {
        return createApiKey(clientId, DEFAULT_VALIDITY);
    }

    // Create an API key with custom validity
    public String createApiKey(
            String clientId,
            Duration validity) {

        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException(
                    "Client ID cannot be empty");
        }

        if (validity == null || validity.isZero()
                || validity.isNegative()) {
            throw new IllegalArgumentException(
                    "API key validity must be positive");
        }

        String rawApiKey = apiKeyGenerator.generateApiKey();

        String hashedApiKey = apiKeyHasher.hash(rawApiKey);

        Instant expiresAt = Instant.now().plus(validity);

        ApiKeyRecord record =
                new ApiKeyRecord(clientId, expiresAt);

        apiKeys.put(hashedApiKey, record);

        return rawApiKey;
    }

    // Authenticate an API key
    public Optional<String> getClientId(String apiKey) {

        if (apiKey == null || apiKey.isBlank()) {
            return Optional.empty();
        }

        String hashedApiKey = apiKeyHasher.hash(apiKey);

        ApiKeyRecord record = apiKeys.get(hashedApiKey);

        if (record == null) {
            return Optional.empty();
        }

        // Check expiration
        if (!record.expiresAt().isAfter(Instant.now())) {

            // Remove only if the mapping is still unchanged
            apiKeys.remove(hashedApiKey, record);

            return Optional.empty();
        }

        return Optional.of(record.clientId());
    }

    // Revoke an API key
    public boolean revokeApiKey(String apiKey) {

        if (apiKey == null || apiKey.isBlank()) {
            return false;
        }

        String hashedApiKey = apiKeyHasher.hash(apiKey);

        return apiKeys.remove(hashedApiKey) != null;
    }
}
