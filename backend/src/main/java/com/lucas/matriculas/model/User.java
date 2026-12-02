package com.lucas.matriculas.model;

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.lucas.matriculas.enums.Role;

/**
 * System account. Students, professors and the secretary share the "users"
 * collection; Spring Data stores the subclass in the _class field (see the
 * {@code @TypeAlias} on each subclass). The email is the login user name.
 */
@Document(collection = "users")
public abstract class User {

    @Id
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Indexed(unique = true)
    private String email;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // BCrypt hash; the plain password is never stored.
    private String passwordHash;

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    private Role role;

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    private Instant createdAt;

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    private Instant updatedAt;

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Soft delete: a deactivated account keeps its history but cannot log in.
    private Instant deletedAt;

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    /** Whether the account can log in (it was not deactivated). */
    public boolean isActive() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Soft-deletes the account. */
    public void deactivate(Instant now) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
