package com.example.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.Map;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorsConfigTest {
    @Test
    void enablesCredentialsOnlyForConfiguredExplicitOrigins() {
        InspectableCorsRegistry registry = new InspectableCorsRegistry();

        new CorsConfig(" https://portal.aquasense.example, http://localhost:3000 ").addCorsMappings(registry);

        CorsConfiguration configuration = registry.configurations().get("/**");
        assertEquals(List.of("https://portal.aquasense.example", "http://localhost:3000"),
                configuration.getAllowedOrigins());
        assertTrue(configuration.getAllowCredentials());
    }

    @Test
    void rejectsWildcardOriginsWhenCredentialsAreEnabled() {
        assertThrows(IllegalArgumentException.class, () -> new CorsConfig("*"));
        assertThrows(IllegalArgumentException.class, () -> new CorsConfig("https://*.example.com"));
    }

    private static class InspectableCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> configurations() {
            return getCorsConfigurations();
        }
    }
}
