
package com.gateway.ratelimiter.authentication;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class AdminTokenServiceTest {

    private AdminTokenService adminTokenService;

    @BeforeEach
    void setUp() {
        adminTokenService =
                new AdminTokenService("test-admin-secret");
    }

    @Test
    void shouldAcceptValidAdminToken() {

        assertTrue(
                adminTokenService.isValid("test-admin-secret")
        );
    }

    @Test
    void shouldRejectInvalidAdminToken() {

        assertFalse(
                adminTokenService.isValid("wrong-secret")
        );
    }

    @Test
    void shouldRejectNullAdminToken() {

        assertFalse(
                adminTokenService.isValid(null)
        );
    }

    @Test
    void shouldRejectEmptyAdminToken() {

        assertFalse(
                adminTokenService.isValid(" ")
        );
    }
}
