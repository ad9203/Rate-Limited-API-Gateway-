
package com.gateway.ratelimiter.authentication;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ApiKeyGeneratorTest {

    @Test
    void shouldGenerateApiKeyWithCorrectPrefix() {

        ApiKeyGenerator generator = new ApiKeyGenerator();

        String apiKey = generator.generateApiKey();

        assertTrue(apiKey.startsWith("gk_"));
    }

    @Test
    void shouldGenerateUniqueApiKeys() {

        ApiKeyGenerator generator = new ApiKeyGenerator();

        String firstKey = generator.generateApiKey();
        String secondKey = generator.generateApiKey();

        assertNotEquals(firstKey, secondKey);
    }

    @Test
    void shouldGenerateCorrectLengthKey() {

        ApiKeyGenerator generator = new ApiKeyGenerator();

        String apiKey = generator.generateApiKey();

        // 32 random bytes = 43 unpadded Base64 characters
        // Plus the 3-character prefix
        assertEquals(46, apiKey.length());
    }
}
