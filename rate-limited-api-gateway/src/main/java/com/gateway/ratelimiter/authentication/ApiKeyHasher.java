
package com.gateway.ratelimiter.authentication;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.springframework.stereotype.Component;

@Component
public class ApiKeyHasher {

    public String hash(String apiKey) {

        try {
            // Create SHA-256 hashing engine
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            // Convert API key into bytes and calculate hash
            byte[] hashBytes = digest.digest(
                    apiKey.getBytes(StandardCharsets.UTF_8)
            );

            // Convert hash bytes into hexadecimal string
            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    exception
            );
        }
    }
}
