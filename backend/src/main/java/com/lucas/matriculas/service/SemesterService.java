package com.lucas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.lucas.matriculas.dto.semester.EnrollmentPeriodRequest;
import com.lucas.matriculas.dto.semester.OfferingRequest;
import com.lucas.matriculas.dto.semester.OfferingResponse;
import com.lucas.matriculas.dto.semester.SemesterRequest;
import com.lucas.matriculas.dto.semester.SemesterResponse;
import com.lucas.matriculas.repository.ProfessorRepository;
import com.lucas.matriculas.repository.RegistrationRepository;
import com.lucas.matriculas.repository.SemesterRepository;
import com.lucas.matriculas.repository.SubjectOfferingRepository;
import com.lucas.matriculas.repository.SubjectRepository;

/**
 * Semester curriculum (offerings) and enrollment period, run by the secretary.
 * Closing the period resolves each offering (ACTIVE with at least 3 students,
 * CANCELLED otherwise), cancels the enrollments in cancelled offerings,
 * confirms pending registrations and notifies billing.
 */
@Service
public class SemesterService {

    private final SemesterRepository semesterRepository;
    private final SubjectOfferingRepository offeringRepository;
    private final SubjectRepository subjectRepository;
    private final ProfessorRepository professorRepository;
    private final RegistrationRepository registrationRepository;
    private final BillingService billingService;

    public SemesterService(
            SemesterRepository semesterRepository,
            SubjectOfferingRepository offeringRepository,
            SubjectRepository subjectRepository,
            ProfessorRepository professorRepository,
            RegistrationRepository registrationRepository,
            BillingService billingService) {
        this.semesterRepository = semesterRepository;
        this.offeringRepository = offeringRepository;
        this.subjectRepository = subjectRepository;
        this.professorRepository = professorRepository;
        this.registrationRepository = registrationRepository;
        this.billingService = billingService;
    }

    public List<SemesterResponse> list() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public SemesterResponse get(String id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public SemesterResponse create(SemesterRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<OfferingResponse> listOfferings(String semesterId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public OfferingResponse addOffering(String semesterId, OfferingRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public OfferingResponse updateOffering(String semesterId, String offeringId, OfferingRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void removeOffering(String semesterId, String offeringId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public SemesterResponse openEnrollment(String semesterId, EnrollmentPeriodRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public SemesterResponse closeEnrollment(String semesterId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
