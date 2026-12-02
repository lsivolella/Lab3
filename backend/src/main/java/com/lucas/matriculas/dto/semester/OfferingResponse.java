package com.lucas.matriculas.dto.semester;

import java.math.BigDecimal;

import com.lucas.matriculas.enums.OfferingStatus;

public record OfferingResponse(
        String id,
        String semesterId,
        String semesterLabel,
        String subjectId,
        String subjectCode,
        String subjectName,
        int credits,
        BigDecimal price,
        String professorId,
        String professorName,
        int enrolledCount,
        int remainingSeats,
        OfferingStatus status) {
}
