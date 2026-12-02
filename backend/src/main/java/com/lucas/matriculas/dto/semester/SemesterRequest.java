package com.lucas.matriculas.dto.semester;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** A new semester, such as 2027/1 (year 2027, term 1). */
public record SemesterRequest(
        @NotNull(message = "Year is required.")
        @Min(value = 2000, message = "Year must be between 2000 and 2100.")
        @Max(value = 2100, message = "Year must be between 2000 and 2100.")
        Integer year,

        @NotNull(message = "Term is required.")
        @Min(value = 1, message = "Term must be 1 or 2.")
        @Max(value = 2, message = "Term must be 1 or 2.")
        Integer term) {
}
