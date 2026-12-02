package com.lucas.matriculas.dto.professor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Professor data entered by the secretary. The initial password is required
 * when creating and optional when updating (blank keeps the current one).
 */
public record ProfessorRequest(
        @NotBlank(message = "Name is required.")
        @Size(max = 150, message = "Name must be at most 150 characters.")
        String name,

        @NotBlank(message = "Email is required.")
        @Email(message = "Invalid email.")
        @Size(max = 254, message = "Email must be at most 254 characters.")
        String email,

        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters.")
        String password) {
}
