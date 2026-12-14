package com.gateway.ratelimiter.authentication;

import java.time.Instant;

public record ApiKeyRecord(
        String clientId,
        Instant expiresAt
) {
}