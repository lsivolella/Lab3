package com.lucas.matriculas.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Login with the email as user name, for students, professors and secretary. */
public record LoginRequest(
        @NotBlank(message = "Email is required.")
        @Email(message = "Invalid email.")
        String email,

        @NotBlank(message = "Password is required.")
        String password) {
}
