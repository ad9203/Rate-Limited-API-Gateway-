
package com.gateway.ratelimiter.authentication;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AdminTokenService {

    private final String adminToken;

    public AdminTokenService(
            @Value("${gateway.admin.token}") String adminToken) {
        this.adminToken = adminToken;
    }

    public boolean isValid(String providedToken) {

        if (providedToken == null || providedToken.isBlank()) {
            return false;
        }

        return MessageDigest.isEqual(
                adminToken.getBytes(StandardCharsets.UTF_8),
                providedToken.getBytes(StandardCharsets.UTF_8)
        );
    }
}
