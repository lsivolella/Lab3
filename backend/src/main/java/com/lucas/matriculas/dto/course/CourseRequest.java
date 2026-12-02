package com.lucas.matriculas.dto.course;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CourseRequest(
        @NotBlank @Size(max = 150) String name,
        @NotNull @Positive Integer credits,
        List<@NotBlank String> subjectIds) {
}
