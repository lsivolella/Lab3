package com.lucas.matriculas.dto.semester;

import jakarta.validation.constraints.NotBlank;

/** A subject in the semester curriculum and the professor who teaches it. */
public record OfferingRequest(
        @NotBlank(message = "Subject is required.")
        String subjectId,

        @NotBlank(message = "Professor is required.")
        String professorId) {
}
