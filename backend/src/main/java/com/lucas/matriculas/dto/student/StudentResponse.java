package com.lucas.matriculas.dto.student;

public record StudentResponse(
        String id,
        String name,
        String email,
        String registrationNumber,
        String courseId,
        String courseName,
        boolean active) {
}
