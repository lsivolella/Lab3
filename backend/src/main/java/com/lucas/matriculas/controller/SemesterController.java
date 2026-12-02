package com.lucas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.lucas.matriculas.dto.semester.EnrollmentPeriodRequest;
import com.lucas.matriculas.dto.semester.OfferingRequest;
import com.lucas.matriculas.dto.semester.OfferingResponse;
import com.lucas.matriculas.dto.semester.SemesterRequest;
import com.lucas.matriculas.dto.semester.SemesterResponse;
import com.lucas.matriculas.service.SemesterService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/semesters")
public class SemesterController {

    private final SemesterService semesterService;

    public SemesterController(SemesterService semesterService) {
        this.semesterService = semesterService;
    }

    @GetMapping
    public List<SemesterResponse> list() {
        return semesterService.list();
    }

    @GetMapping("/{id}")
    public SemesterResponse get(@PathVariable String id) {
        return semesterService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SemesterResponse create(@Valid @RequestBody SemesterRequest request) {
        return semesterService.create(request);
    }

    @GetMapping("/{id}/offerings")
    public List<OfferingResponse> listOfferings(@PathVariable String id) {
        return semesterService.listOfferings(id);
    }

    @PostMapping("/{id}/offerings")
    @ResponseStatus(HttpStatus.CREATED)
    public OfferingResponse addOffering(@PathVariable String id, @Valid @RequestBody OfferingRequest request) {
        return semesterService.addOffering(id, request);
    }

    @PutMapping("/{id}/offerings/{offeringId}")
    public OfferingResponse updateOffering(
            @PathVariable String id,
            @PathVariable String offeringId,
            @Valid @RequestBody OfferingRequest request) {
        return semesterService.updateOffering(id, offeringId, request);
    }

    @DeleteMapping("/{id}/offerings/{offeringId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeOffering(@PathVariable String id, @PathVariable String offeringId) {
        semesterService.removeOffering(id, offeringId);
    }

    @PostMapping("/{id}/enrollment-period/open")
    public SemesterResponse openEnrollment(@PathVariable String id, @Valid @RequestBody EnrollmentPeriodRequest request) {
        return semesterService.openEnrollment(id, request);
    }

    @PostMapping("/{id}/enrollment-period/close")
    public SemesterResponse closeEnrollment(@PathVariable String id) {
        return semesterService.closeEnrollment(id);
    }
}
