package com.lucas.matriculas.dto.registration;

import com.lucas.matriculas.enums.EnrollmentType;

/** A student in the class list of an offering. */
public record EnrolledStudentResponse(
        String studentId,
        String name,
        String registrationNumber,
        String email,
        EnrollmentType type) {
}
