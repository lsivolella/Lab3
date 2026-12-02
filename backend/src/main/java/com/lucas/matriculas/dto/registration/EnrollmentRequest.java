package com.lucas.matriculas.dto.registration;

import com.lucas.matriculas.enums.EnrollmentType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EnrollmentRequest(
        @NotBlank(message = "Offering is required.")
        String offeringId,

        @NotNull(message = "Enrollment type is required.")
        EnrollmentType type) {
}
