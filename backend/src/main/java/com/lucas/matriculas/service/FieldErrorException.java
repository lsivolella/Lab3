package com.lucas.matriculas.service;

import org.springframework.http.HttpStatus;

/**
 * A business rule broken by one field of the request, e.g. an email already
 * in use. ApiExceptionHandler answers with the same "errors" map as Bean
 * Validation, so the form highlights the field.
 */
public class FieldErrorException extends RuntimeException {

    private final HttpStatus status;
    private final String field;

    public FieldErrorException(HttpStatus status, String field, String message) {
        super(message);
        this.status = status;
        this.field = field;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getField() {
        return field;
    }
}
