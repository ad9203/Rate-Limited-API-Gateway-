
package com.gateway.ratelimiter.authentication;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ApiKeyServiceTest {

    private ApiKeyService apiKeyService;

    @BeforeEach
    void setUp() {

        ApiKeyGenerator generator = new ApiKeyGenerator();
        ApiKeyHasher hasher = new ApiKeyHasher();

        apiKeyService = new ApiKeyService(generator, hasher);
    }

    @Test
    void shouldGenerateAndRegisterApiKey() {

        String apiKey = apiKeyService.createApiKey("client-101");

        assertNotNull(apiKey);
        assertTrue(apiKey.startsWith("gk_"));
    }

    @Test
    void shouldReturnCorrectClientIdForValidKey() {

        String apiKey = apiKeyService.createApiKey("client-101");

        String clientId = apiKeyService
                .getClientId(apiKey)
                .orElse(null);

        assertEquals("client-101", clientId);
    }

    @Test
    void shouldRejectInvalidApiKey() {

        assertTrue(
                apiKeyService.getClientId("invalid-key").isEmpty()
        );
    }

    @Test
    void shouldRejectNullApiKey() {

        assertTrue(
                apiKeyService.getClientId(null).isEmpty()
        );
    }

    @Test
    void shouldRejectEmptyClientId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> apiKeyService.createApiKey(" ")
        );
    }
    
    @Test
    void shouldRejectExpiredApiKey() throws InterruptedException {

        String apiKey = apiKeyService.createApiKey(
                "client-101",
                java.time.Duration.ofMillis(100)
        );

        Thread.sleep(150);

        assertTrue(apiKeyService.getClientId(apiKey).isEmpty());
    }

    @Test
    void shouldRevokeValidApiKey() {

        String apiKey = apiKeyService.createApiKey("client-101");

        boolean revoked = apiKeyService.revokeApiKey(apiKey);

        assertTrue(revoked);

        assertTrue(apiKeyService.getClientId(apiKey).isEmpty());
    }

    @Test
    void shouldReturnFalseWhenRevokingInvalidKey() {

        assertFalse(
                apiKeyService.revokeApiKey("invalid-key")
        );
    }

    @Test
    void shouldRejectZeroValidity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> apiKeyService.createApiKey(
                        "client-101",
                        java.time.Duration.ZERO
                )
        );
    }

    @Test
    void shouldRejectNegativeValidity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> apiKeyService.createApiKey(
                        "client-101",
                        java.time.Duration.ofDays(-1)
                )
        );
    }
}
