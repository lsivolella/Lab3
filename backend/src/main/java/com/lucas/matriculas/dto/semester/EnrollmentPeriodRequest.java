package com.lucas.matriculas.dto.semester;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

/** Dates of the enrollment period; the end must be after the start. */
public record EnrollmentPeriodRequest(
        @NotNull(message = "Start date is required.")
        LocalDate enrollmentStart,

        @NotNull(message = "End date is required.")
        LocalDate enrollmentEnd) {
}
