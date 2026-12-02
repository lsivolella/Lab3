package com.lucas.matriculas.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.lucas.matriculas.dto.registration.EnrolledStudentResponse;
import com.lucas.matriculas.dto.semester.OfferingResponse;
import com.lucas.matriculas.service.ClassRosterService;

@RestController
public class ClassRosterController {

    private final ClassRosterService classRosterService;

    public ClassRosterController(ClassRosterService classRosterService) {
        this.classRosterService = classRosterService;
    }

    /** Offerings taught by the logged-in professor. */
    @GetMapping("/api/classes")
    public List<OfferingResponse> myOfferings(Authentication authentication) {
        return classRosterService.listMyOfferings(authentication.getName());
    }

    @GetMapping("/api/offerings/{offeringId}/students")
    public List<EnrolledStudentResponse> students(Authentication authentication, @PathVariable String offeringId) {
        return classRosterService.listStudents(offeringId, authentication.getName());
    }
}
