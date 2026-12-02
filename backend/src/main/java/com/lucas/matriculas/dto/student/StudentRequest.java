package com.lucas.matriculas.dto.student;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Student data entered by the secretary. The initial password is required
 * when creating and optional when updating (blank keeps the current one).
 */
public record StudentRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 20) String registrationNumber,
        @NotBlank String courseId,
        @Size(min = 8, max = 72) String password) {
}
