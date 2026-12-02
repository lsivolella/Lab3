package com.lucas.matriculas.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.lucas.matriculas.service.FieldErrorException;

/**
 * Turns controller errors into JSON (RFC 9457 "problem details"), so the React
 * app can show the message. Validation errors add an "errors" map with one
 * message per field, e.g. { "errors": { "email": "Invalid email." } }.
 * ResponseStatusException (e.g. 409 "Email already registered.") is handled by
 * the base class and keeps its reason as "detail". FieldErrorException (a rule
 * broken by one field) answers with both "detail" and the "errors" map.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> errors.putIfAbsent(
                error.getField(),
                error.getDefaultMessage()));

        ProblemDetail body = ex.getBody();
        body.setDetail("Validation failed.");
        body.setProperty("errors", errors);

        return handleExceptionInternal(ex, body, headers, status, request);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthentication(AuthenticationException ex) {
        // Same message for unknown email, wrong password and deactivated account.
        return ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password.");
    }

    @ExceptionHandler(FieldErrorException.class)
    public ProblemDetail handleFieldError(FieldErrorException ex) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(ex.getStatus(), ex.getMessage());
        body.setProperty("errors", Map.of(ex.getField(), ex.getMessage()));
        return body;
    }

    /**
     * A unique index was hit by two requests at the same time (the services
     * check uniqueness first, so this only happens in a race).
     */
    @ExceptionHandler(DuplicateKeyException.class)
    public ProblemDetail handleDuplicateKey(DuplicateKeyException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Already registered.");
    }
}
