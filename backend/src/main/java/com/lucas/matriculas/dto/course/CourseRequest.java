package com.lucas.matriculas.dto.course;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Course data entered by the secretary; subjectIds may be empty or omitted. */
public record CourseRequest(
        @NotBlank(message = "Name is required.")
        @Size(max = 150, message = "Name must be at most 150 characters.")
        String name,

        @NotNull(message = "Credits are required.")
        @Positive(message = "Credits must be greater than zero.")
        Integer credits,

        List<@NotBlank(message = "Subject not found.") String> subjectIds) {
}
