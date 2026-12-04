package com.example.forum.security;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Context-level proof that the container refuses to start without a usable JWT secret. */
class JwtSecretStartupTest {

    @Configuration
    static class Config {
        @Bean
        JwtTokenProvider jwtTokenProvider() {
            return new JwtTokenProvider();
        }
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner().withUserConfiguration(Config.class);

    @Test
    void contextFailsWhenSecretUnset() {
        runner.run(ctx -> assertNotNull(ctx.getStartupFailure()));
    }

    @Test
    void contextFailsWhenSecretTooShort() {
        runner.withPropertyValues("app.jwt.secret=short").run(ctx -> assertNotNull(ctx.getStartupFailure()));
    }

    @Test
    void contextStartsWithLongEnoughSecret() {
        runner.withPropertyValues("app.jwt.secret=" + "x".repeat(40))
                .run(ctx -> assertTrue(ctx.getStartupFailure() == null));
    }
}
