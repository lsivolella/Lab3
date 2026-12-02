package com.lucas.matriculas.config;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.lucas.matriculas.config.SeedProperties.SeedAccount;
import com.lucas.matriculas.enums.Role;
import com.lucas.matriculas.model.Secretary;
import com.lucas.matriculas.repository.UserRepository;
import com.lucas.matriculas.service.UserService;

/**
 * Creates the secretary account configured under app.seed.secretary on
 * startup. There is no self-registration: the secretary is the first user and
 * creates the professors and students. An existing account (same email) is
 * left untouched.
 */
@Component
@Order(1)
@EnableConfigurationProperties(SeedProperties.class)
public class SecretarySeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SecretarySeeder.class);

    private final SeedProperties properties;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SecretarySeeder(
            SeedProperties properties,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.properties = properties;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        SeedAccount seed = properties.secretary();

        if (seed.email() == null || seed.email().isBlank()
                || seed.password() == null || seed.password().isBlank()) {
            log.warn("Skipping the secretary seed: email or password not configured.");
            return;
        }

        String email = UserService.normalizeEmail(seed.email());

        if (userRepository.existsByEmail(email)) {
            return;
        }

        Instant now = Instant.now();
        Secretary secretary = new Secretary();

        secretary.setName(seed.name());
        secretary.setEmail(email);
        secretary.setPasswordHash(passwordEncoder.encode(seed.password()));
        secretary.setRole(Role.SECRETARY);
        secretary.setCreatedAt(now);
        secretary.setUpdatedAt(now);

        userRepository.save(secretary);

        log.info("Secretary account created: {}.", email);
    }
}
