package com.lucas.matriculas.dto.registration;

import com.lucas.matriculas.enums.EnrollmentType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EnrollmentRequest(@NotBlank String offeringId, @NotNull EnrollmentType type) {
}
