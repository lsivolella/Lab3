package com.lucas.matriculas.service;

import java.time.Instant;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.lucas.matriculas.dto.user.ChangePasswordRequest;
import com.lucas.matriculas.dto.user.UserResponse;
import com.lucas.matriculas.model.User;
import com.lucas.matriculas.repository.UserRepository;

/** The logged-in user and password change, for every profile. */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse getCurrentUser(String email) {
        User user = findUser(email);

        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }

    /** Changes the password after checking the current one. */
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = findUser(email);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setUpdatedAt(Instant.now());

        userRepository.save(user);
    }

    /**
     * Fills the account fields of a professor or student created or changed by
     * the secretary. The email must not belong to another user. The password
     * is required for a new account; for an existing one, blank keeps it.
     */
    public void applyAccount(User user, String name, String email, String password, Instant now) {
        String normalizedEmail = normalizeEmail(email);
        boolean isNew = user.getId() == null;

        userRepository.findByEmail(normalizedEmail)
                .filter(owner -> isNew || !owner.getId().equals(user.getId()))
                .ifPresent(owner -> {
                    throw new FieldErrorException(HttpStatus.CONFLICT, "email", "Email already registered.");
                });

        boolean hasPassword = password != null && !password.isBlank();

        if (isNew && !hasPassword) {
            throw new FieldErrorException(HttpStatus.BAD_REQUEST, "password", "Password is required.");
        }

        user.setName(name.trim());
        user.setEmail(normalizedEmail);
        user.setUpdatedAt(now);

        if (hasPassword) {
            user.setPasswordHash(passwordEncoder.encode(password));
        }

        if (isNew) {
            user.setCreatedAt(now);
        }
    }

    /** Emails are stored trimmed and in lower case, so login ignores case. */
    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private User findUser(String email) {
        return userRepository.findByEmail(normalizeEmail(email))
                .filter(User::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found."));
    }
}
