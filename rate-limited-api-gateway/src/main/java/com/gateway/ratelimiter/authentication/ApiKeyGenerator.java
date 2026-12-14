
package com.gateway.ratelimiter.authentication;

import java.security.SecureRandom;
import java.util.Base64;

import org.springframework.stereotype.Component;

@Component
public class ApiKeyGenerator {

    private final SecureRandom secureRandom = new SecureRandom();

    public String generateApiKey() {

        // Generate 32 cryptographically secure random bytes
        byte[] randomBytes = new byte[32];

        secureRandom.nextBytes(randomBytes);

        // Convert binary bytes into a URL-safe string
        String encodedKey = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        // Add a recognizable prefix
        return "gk_" + encodedKey;
    }
}
