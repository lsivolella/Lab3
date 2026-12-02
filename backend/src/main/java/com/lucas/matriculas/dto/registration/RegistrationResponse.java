package com.lucas.matriculas.dto.registration;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.lucas.matriculas.dto.semester.SemesterResponse;

/**
 * The student's registration in the semester, with the slots still free for
 * each enrollment type and the totals that will be billed. Carries the
 * semester itself (dates and whether the period is open today), since
 * students cannot read the secretary's semester endpoints.
 */
public record RegistrationResponse(
        String id,
        SemesterResponse semester,
        List<EnrollmentResponse> enrollments,
        int mandatoryCount,
        int mandatoryLimit,
        int electiveCount,
        int electiveLimit,
        int totalCredits,
        BigDecimal totalAmount,
        Instant confirmedAt,
        Instant lastBilledAt) {
}
