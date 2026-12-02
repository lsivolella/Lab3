package com.lucas.matriculas.dto.registration;

import java.math.BigDecimal;
import java.time.Instant;

import com.lucas.matriculas.enums.CancellationReason;
import com.lucas.matriculas.enums.EnrollmentStatus;
import com.lucas.matriculas.enums.EnrollmentType;
import com.lucas.matriculas.enums.OfferingStatus;

public record EnrollmentResponse(
        String offeringId,
        String subjectCode,
        String subjectName,
        int credits,
        BigDecimal price,
        String professorName,
        EnrollmentType type,
        EnrollmentStatus status,
        CancellationReason cancellationReason,
        OfferingStatus offeringStatus,
        Instant enrolledAt,
        Instant cancelledAt) {
}
