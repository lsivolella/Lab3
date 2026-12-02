package com.lucas.matriculas.dto.subject;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Subject data entered by the secretary. The price is charged to the student. */
public record SubjectRequest(
        @NotBlank(message = "Code is required.")
        @Size(max = 20, message = "Code must be at most 20 characters.")
        String code,

        @NotBlank(message = "Name is required.")
        @Size(max = 150, message = "Name must be at most 150 characters.")
        String name,

        @NotNull(message = "Credits are required.")
        @Positive(message = "Credits must be greater than zero.")
        Integer credits,

        @NotNull(message = "Price is required.")
        @DecimalMin(value = "0.00", message = "Price cannot be negative.")
        @Digits(integer = 8, fraction = 2, message = "Price must have up to 8 digits and 2 decimals.")
        BigDecimal price) {
}
