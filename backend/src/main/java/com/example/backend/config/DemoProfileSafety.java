package com.example.backend.config;

import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;

import java.util.ArrayList;
import java.util.List;

public final class DemoProfileSafety {
    private static final String DEMO_DATABASE_URL =
            "jdbc:h2:mem:aquasense-demo;MODE=MySQL;DB_CLOSE_DELAY=-1";

    private DemoProfileSafety() {
    }

    public static void verify(Environment environment) {
        if (!environment.acceptsProfiles(Profiles.of("demo"))) {
            return;
        }

        boolean safeDataSource = DEMO_DATABASE_URL.equals(environment.getProperty("spring.datasource.url"))
                && "org.h2.Driver".equals(environment.getProperty("spring.datasource.driver-class-name"))
                && "sa".equals(environment.getProperty("spring.datasource.username"))
                && "".equals(environment.getProperty("spring.datasource.password"));
        boolean safeInitialization = "create-drop".equals(environment.getProperty("spring.jpa.hibernate.ddl-auto"))
                && "never".equals(environment.getProperty("spring.sql.init.mode"))
                && "false".equalsIgnoreCase(environment.getProperty("spring.flyway.enabled"))
                && !environment.containsProperty("spring.jpa.properties.hibernate.hbm2ddl.auto");
        String setupToken = environment.getProperty("app.demo-admin.setup-token", "");
        String jwtSecret = environment.getProperty("app.jwt.secret", "");

        List<String> violations = new ArrayList<>();
        if (!safeDataSource) {
            violations.add("spring.datasource settings must use the isolated in-memory H2 demo database");
        }
        if (!safeInitialization) {
            violations.add("Hibernate must use create-drop, SQL initialization must be never, Flyway must be disabled, and the Hibernate schema override must be unset");
        }
        if (!"127.0.0.1".equals(environment.getProperty("server.address"))) {
            violations.add("server.address must be 127.0.0.1");
        }
        if (setupToken.length() < 32) {
            violations.add("app.demo-admin.setup-token must be configured with at least 32 characters");
        }
        if (jwtSecret.length() < 32) {
            violations.add("APP_JWT_SECRET must be configured with at least 32 characters");
        }

        if (!violations.isEmpty()) {
            throw new IllegalStateException("Demo profile startup refused: " + String.join("; ", violations) + ".");
        }
    }
}
