
package com.gateway.ratelimiter.authentication;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ApiKeyHasherTest {

    private final ApiKeyHasher hasher = new ApiKeyHasher();

    @Test
    void shouldGenerate64CharacterHash() {

        String apiKey = "gk_test123";

        String hash = hasher.hash(apiKey);

        assertEquals(64, hash.length());
    }

    @Test
    void sameInputShouldGenerateSameHash() {

        String apiKey = "gk_test123";

        String firstHash = hasher.hash(apiKey);
        String secondHash = hasher.hash(apiKey);

        assertEquals(firstHash, secondHash);
    }

    @Test
    void differentInputsShouldGenerateDifferentHashes() {

        String firstHash = hasher.hash("gk_client101");
        String secondHash = hasher.hash("gk_client102");

        assertNotEquals(firstHash, secondHash);
    }
}
