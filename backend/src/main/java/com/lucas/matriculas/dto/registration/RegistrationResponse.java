package com.lucas.matriculas.dto.registration;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * The student's registration in the semester, with the slots still free for
 * each enrollment type and the totals that will be billed.
 */
public record RegistrationResponse(
        String id,
        String semesterId,
        String semesterLabel,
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
