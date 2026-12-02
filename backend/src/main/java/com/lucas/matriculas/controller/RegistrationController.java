package com.lucas.matriculas.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lucas.matriculas.dto.registration.EnrollmentRequest;
import com.lucas.matriculas.dto.registration.RegistrationResponse;
import com.lucas.matriculas.dto.semester.OfferingResponse;
import com.lucas.matriculas.service.RegistrationService;

import jakarta.validation.Valid;

/** The logged-in student registration in the semester with an open period. */
@RestController
@RequestMapping("/api/registrations")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/offerings")
    public List<OfferingResponse> availableOfferings() {
        return registrationService.listAvailableOfferings();
    }

    @GetMapping("/me")
    public RegistrationResponse myRegistration(Authentication authentication) {
        return registrationService.getMyRegistration(authentication.getName());
    }

    @PostMapping("/me/enrollments")
    public RegistrationResponse enroll(Authentication authentication, @Valid @RequestBody EnrollmentRequest request) {
        return registrationService.enroll(authentication.getName(), request);
    }

    @DeleteMapping("/me/enrollments/{offeringId}")
    public RegistrationResponse cancel(Authentication authentication, @PathVariable String offeringId) {
        return registrationService.cancel(authentication.getName(), offeringId);
    }

    @PostMapping("/me/confirm")
    public RegistrationResponse confirm(Authentication authentication) {
        return registrationService.confirm(authentication.getName());
    }
}
