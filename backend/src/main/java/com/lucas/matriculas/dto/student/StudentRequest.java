package com.lucas.matriculas.dto.student;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Student data entered by the secretary. The initial password is required
 * when creating and optional when updating (blank keeps the current one).
 */
public record StudentRequest(
        @NotBlank(message = "Name is required.")
        @Size(max = 150, message = "Name must be at most 150 characters.")
        String name,

        @NotBlank(message = "Email is required.")
        @Email(message = "Invalid email.")
        @Size(max = 254, message = "Email must be at most 254 characters.")
        String email,

        @NotBlank(message = "Registration number is required.")
        @Size(max = 20, message = "Registration number must be at most 20 characters.")
        String registrationNumber,

        @NotBlank(message = "Course is required.")
        String courseId,

        @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters.")
        String password) {
}
