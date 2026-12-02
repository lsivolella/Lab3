package com.lucas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.lucas.matriculas.dto.registration.EnrollmentRequest;
import com.lucas.matriculas.dto.registration.RegistrationResponse;
import com.lucas.matriculas.dto.semester.OfferingResponse;
import com.lucas.matriculas.repository.ProfessorRepository;
import com.lucas.matriculas.repository.RegistrationRepository;
import com.lucas.matriculas.repository.SemesterRepository;
import com.lucas.matriculas.repository.StudentRepository;
import com.lucas.matriculas.repository.SubjectOfferingRepository;
import com.lucas.matriculas.repository.SubjectRepository;

/**
 * Student actions during the enrollment period: list the offerings, enroll,
 * cancel and confirm the semester registration. Seats are reserved and
 * released atomically through the repository, and billing is notified on
 * every change once the registration is confirmed.
 */
@Service
public class RegistrationService {

    private final StudentRepository studentRepository;
    private final SemesterRepository semesterRepository;
    private final SubjectOfferingRepository offeringRepository;
    private final SubjectRepository subjectRepository;
    private final ProfessorRepository professorRepository;
    private final RegistrationRepository registrationRepository;
    private final BillingService billingService;

    public RegistrationService(
            StudentRepository studentRepository,
            SemesterRepository semesterRepository,
            SubjectOfferingRepository offeringRepository,
            SubjectRepository subjectRepository,
            ProfessorRepository professorRepository,
            RegistrationRepository registrationRepository,
            BillingService billingService) {
        this.studentRepository = studentRepository;
        this.semesterRepository = semesterRepository;
        this.offeringRepository = offeringRepository;
        this.subjectRepository = subjectRepository;
        this.professorRepository = professorRepository;
        this.registrationRepository = registrationRepository;
        this.billingService = billingService;
    }

    /** Offerings of the semester whose enrollment period is open. */
    public List<OfferingResponse> listAvailableOfferings() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public RegistrationResponse getMyRegistration(String studentEmail) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public RegistrationResponse enroll(String studentEmail, EnrollmentRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public RegistrationResponse cancel(String studentEmail, String offeringId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public RegistrationResponse confirm(String studentEmail) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
