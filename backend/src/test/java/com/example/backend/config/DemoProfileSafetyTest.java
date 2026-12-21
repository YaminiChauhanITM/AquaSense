package com.example.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DemoProfileSafetyTest {
    private MockEnvironment validDemoEnvironment() {
        return new MockEnvironment()
                .withProperty("spring.datasource.url", "jdbc:h2:mem:aquasense-demo;MODE=MySQL;DB_CLOSE_DELAY=-1")
                .withProperty("spring.datasource.driver-class-name", "org.h2.Driver")
                .withProperty("spring.datasource.username", "sa")
                .withProperty("spring.datasource.password", "")
                .withProperty("spring.jpa.hibernate.ddl-auto", "create-drop")
                .withProperty("spring.sql.init.mode", "never")
                .withProperty("spring.flyway.enabled", "false")
                .withProperty("server.address", "127.0.0.1")
                .withProperty("app.demo-admin.setup-token", "test-only-demo-setup-token-long-enough")
                .withProperty("app.jwt.secret", "test-only-demo-jwt-secret-long-enough");
    }

    @Test
    void acceptsOnlyTheConfiguredH2DemoDatasource() {
        MockEnvironment environment = validDemoEnvironment();
        environment.setActiveProfiles("demo");

        assertDoesNotThrow(() -> DemoProfileSafety.verify(environment));
    }

    @Test
    void rejectsAnyDatasourceOverrideInTheDemoProfile() {
        MockEnvironment environment = validDemoEnvironment()
                .withProperty("spring.datasource.url", "jdbc:mysql://localhost:3306/wqm");
        environment.setActiveProfiles("demo");

        IllegalStateException exception =
                assertThrows(IllegalStateException.class, () -> DemoProfileSafety.verify(environment));

        assertTrue(exception.getMessage().contains("spring.datasource settings"));
        assertFalse(exception.getMessage().contains("jdbc:mysql://localhost:3306/wqm"));
    }

    @Test
    void identifiesMissingSetupTokenWithoutExposingItsValue() {
        MockEnvironment environment = validDemoEnvironment()
                .withProperty("app.demo-admin.setup-token", "");
        environment.setActiveProfiles("demo");

        IllegalStateException exception =
                assertThrows(IllegalStateException.class, () -> DemoProfileSafety.verify(environment));

        assertTrue(exception.getMessage().contains("app.demo-admin.setup-token"));
        assertTrue(exception.getMessage().contains("at least 32 characters"));
    }

    @Test
    void identifiesMissingJwtSecretWithoutExposingItsValue() {
        MockEnvironment environment = validDemoEnvironment()
                .withProperty("app.jwt.secret", "");
        environment.setActiveProfiles("demo");

        IllegalStateException exception =
                assertThrows(IllegalStateException.class, () -> DemoProfileSafety.verify(environment));

        assertTrue(exception.getMessage().contains("APP_JWT_SECRET"));
        assertTrue(exception.getMessage().contains("at least 32 characters"));
    }

    @Test
    void rejectsDemoProfileWithoutLoopbackBindingOrStrongSetupToken() {
        MockEnvironment environment = validDemoEnvironment()
                .withProperty("server.address", "0.0.0.0")
                .withProperty("app.demo-admin.setup-token", "short");
        environment.setActiveProfiles("demo");

        IllegalStateException exception =
                assertThrows(IllegalStateException.class, () -> DemoProfileSafety.verify(environment));

        assertTrue(exception.getMessage().contains("server.address must be 127.0.0.1"));
        assertTrue(exception.getMessage().contains("app.demo-admin.setup-token"));
        assertFalse(exception.getMessage().contains("short"));
    }

    @Test
    void leavesOtherProfilesUnaffected() {
        MockEnvironment environment = new MockEnvironment().withProperty(
                "spring.datasource.url", "jdbc:mysql://localhost:3306/wqm");
        environment.setActiveProfiles("prod");

        assertDoesNotThrow(() -> DemoProfileSafety.verify(environment));
    }
}
