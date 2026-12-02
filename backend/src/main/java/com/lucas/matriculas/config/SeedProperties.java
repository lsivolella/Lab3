package com.lucas.matriculas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Accounts created on startup (see application.properties, prefix app.seed).
 * Passwords come from backend/.env.
 */
@ConfigurationProperties(prefix = "app.seed")
public record SeedProperties(SeedAccount secretary, Demo demo) {

    public SeedProperties {
        secretary = secretary == null ? new SeedAccount(null, null, null) : secretary;
        demo = demo == null ? new Demo(false, null) : demo;
    }

    /** The secretary account: nobody self-registers, so it is the first user. */
    public record SeedAccount(String name, String email, String password) {
    }

    /** Demo data used to try the system (see DemoDataSeeder). */
    public record Demo(boolean enabled, String password) {
    }
}
