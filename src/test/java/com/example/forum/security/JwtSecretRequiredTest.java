package com.example.forum.security;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * The JWT secret must come from configuration with no hardcoded fallback, and
 * the app must refuse to start when it is missing or too short.
 */
class JwtSecretRequiredTest {

    private static JwtTokenProvider providerWithSecret(String secret) {
        JwtTokenProvider provider = new JwtTokenProvider();
        ReflectionTestUtils.setField(provider, "jwtSecret", secret);
        ReflectionTestUtils.setField(provider, "jwtExpirationMs", 1000L);
        return provider;
    }

    @Test
    void refusesToStartWithTooShortSecret() {
        assertThrows(RuntimeException.class, () -> providerWithSecret("short").init());
    }

    @Test
    void refusesToStartWithBlankSecret() {
        assertThrows(RuntimeException.class, () -> providerWithSecret("").init());
    }

    @Test
    void secretPropertyHasNoDefaultFallback() throws Exception {
        var field = JwtTokenProvider.class.getDeclaredField("jwtSecret");
        String expr = field.getAnnotation(org.springframework.beans.factory.annotation.Value.class).value();
        if (expr.contains(":")) {
            throw new AssertionError("@Value for the JWT secret must not declare a default fallback");
        }
    }
}
