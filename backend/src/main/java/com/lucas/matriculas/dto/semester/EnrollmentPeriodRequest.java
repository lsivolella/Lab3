package com.lucas.matriculas.dto.semester;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public record EnrollmentPeriodRequest(
        @NotNull LocalDate enrollmentStart,
        @NotNull LocalDate enrollmentEnd) {
}
