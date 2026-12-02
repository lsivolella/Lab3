package com.lucas.matriculas.dto.semester;

import java.time.Instant;
import java.time.LocalDate;

import com.lucas.matriculas.enums.SemesterStatus;

public record SemesterResponse(
        String id,
        int year,
        int term,
        String label,
        LocalDate enrollmentStart,
        LocalDate enrollmentEnd,
        SemesterStatus status,
        boolean enrollmentOpen,
        Instant closedAt) {
}
