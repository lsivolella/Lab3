package com.lucas.matriculas.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.lucas.matriculas.dto.semester.EnrollmentPeriodRequest;
import com.lucas.matriculas.dto.semester.OfferingRequest;
import com.lucas.matriculas.dto.semester.OfferingResponse;
import com.lucas.matriculas.dto.semester.SemesterRequest;
import com.lucas.matriculas.dto.semester.SemesterResponse;
import com.lucas.matriculas.enums.BillingNotificationType;
import com.lucas.matriculas.enums.CancellationReason;
import com.lucas.matriculas.enums.OfferingStatus;
import com.lucas.matriculas.enums.SemesterStatus;
import com.lucas.matriculas.model.Enrollment;
import com.lucas.matriculas.model.Registration;
import com.lucas.matriculas.model.Semester;
import com.lucas.matriculas.model.SubjectOffering;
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
    private final OfferingMapper offeringMapper;

    public SemesterService(
            SemesterRepository semesterRepository,
            SubjectOfferingRepository offeringRepository,
            SubjectRepository subjectRepository,
            ProfessorRepository professorRepository,
            RegistrationRepository registrationRepository,
            BillingService billingService,
            OfferingMapper offeringMapper) {
        this.semesterRepository = semesterRepository;
        this.offeringRepository = offeringRepository;
        this.subjectRepository = subjectRepository;
        this.professorRepository = professorRepository;
        this.registrationRepository = registrationRepository;
        this.billingService = billingService;
        this.offeringMapper = offeringMapper;
    }

    /** Every semester, the most recent first. */
    public List<SemesterResponse> list() {
        return semesterRepository.findAll().stream()
                .sorted(Comparator.comparing(Semester::getYear)
                        .thenComparing(Semester::getTerm)
                        .reversed())
                .map(SemesterService::toResponse)
                .toList();
    }

    public SemesterResponse get(String id) {
        return toResponse(findSemester(id));
    }

    public SemesterResponse create(SemesterRequest request) {
        if (semesterRepository.existsByYearAndTerm(request.year(), request.term())) {
            throw new FieldErrorException(HttpStatus.CONFLICT, "term", "Semester already registered.");
        }

        Semester semester = new Semester();
        semester.setYear(request.year());
        semester.setTerm(request.term());

        return toResponse(semesterRepository.save(semester));
    }

    public List<OfferingResponse> listOfferings(String semesterId) {
        findSemester(semesterId);
        return offeringMapper.toResponses(offeringRepository.findBySemesterId(semesterId));
    }

    public OfferingResponse addOffering(String semesterId, OfferingRequest request) {
        Semester semester = findSemester(semesterId);
        checkCurriculumEditable(semester);
        checkOffering(semesterId, request, null);

        SubjectOffering offering = new SubjectOffering();
        offering.setSemesterId(semesterId);
        offering.setSubjectId(request.subjectId());
        offering.setProfessorId(request.professorId());

        return offeringMapper.toResponse(offeringRepository.save(offering));
    }

    public OfferingResponse updateOffering(String semesterId, String offeringId, OfferingRequest request) {
        Semester semester = findSemester(semesterId);
        SubjectOffering offering = findOffering(semesterId, offeringId);
        checkCurriculumEditable(semester);
        checkOffering(semesterId, request, offering);

        offering.setSubjectId(request.subjectId());
        offering.setProfessorId(request.professorId());

        return offeringMapper.toResponse(offeringRepository.save(offering));
    }

    public void removeOffering(String semesterId, String offeringId) {
        Semester semester = findSemester(semesterId);
        SubjectOffering offering = findOffering(semesterId, offeringId);
        checkCurriculumEditable(semester);

        offeringRepository.delete(offering);
    }

    /**
     * Opens the enrollment period: only from PLANNING, with at least one
     * offering, and while no other semester has its period open.
     */
    public SemesterResponse openEnrollment(String semesterId, EnrollmentPeriodRequest request) {
        Semester semester = findSemester(semesterId);

        if (semester.getStatus() != SemesterStatus.PLANNING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Enrollment period was already opened.");
        }

        if (!request.enrollmentEnd().isAfter(request.enrollmentStart())) {
            throw new FieldErrorException(
                    HttpStatus.BAD_REQUEST,
                    "enrollmentEnd",
                    "End date must be after start date.");
        }

        if (offeringRepository.findBySemesterId(semesterId).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Curriculum has no offerings.");
        }

        if (semesterRepository.findFirstByStatus(SemesterStatus.ENROLLMENT_OPEN).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Another semester already has its enrollment period open.");
        }

        semester.openEnrollment(request.enrollmentStart(), request.enrollmentEnd());

        return toResponse(semesterRepository.save(semester));
    }

    /**
     * Closes the enrollment period (US09): each offering becomes ACTIVE (at
     * least 3 students) or CANCELLED; enrollments in cancelled offerings are
     * cancelled; registrations not confirmed by the students are confirmed;
     * billing receives the final situation of every affected student.
     */
    public SemesterResponse closeEnrollment(String semesterId) {
        Semester semester = findSemester(semesterId);

        if (semester.getStatus() != SemesterStatus.ENROLLMENT_OPEN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Enrollment period is not open.");
        }

        Instant now = Instant.now();

        // Closed first, so no student enrolls while the offerings are resolved.
        semester.close(now);
        semesterRepository.save(semester);

        List<SubjectOffering> offerings = offeringRepository.findBySemesterId(semesterId);
        offerings.forEach(SubjectOffering::resolveEnrollmentPeriod);
        offeringRepository.saveAll(offerings);

        Set<String> cancelled = offerings.stream()
                .filter(offering -> offering.getStatus() == OfferingStatus.CANCELLED)
                .map(SubjectOffering::getId)
                .collect(Collectors.toSet());

        for (Registration registration : registrationRepository.findBySemesterId(semesterId)) {
            closeRegistration(registration, cancelled, now);
        }

        return toResponse(semester);
    }

    /** Applies the closing to one student's registration and bills it if it changed. */
    private void closeRegistration(Registration registration, Set<String> cancelledOfferings, Instant now) {
        List<String> lost = registration.activeEnrollments().stream()
                .map(Enrollment::getOfferingId)
                .filter(cancelledOfferings::contains)
                .toList();
        lost.forEach(offeringId -> registration.cancel(offeringId, CancellationReason.OFFERING_CANCELLED, now));

        BillingNotificationType notice = null;

        if (!registration.isConfirmed()) {
            // Nothing left to bill: the student was never billed, so no notice.
            if (!registration.activeEnrollments().isEmpty()) {
                registration.confirm(now);
                notice = BillingNotificationType.CONFIRMATION;
            }
        } else if (!lost.isEmpty()) {
            notice = BillingNotificationType.ADJUSTMENT;
        }

        if (!lost.isEmpty() || notice != null) {
            registrationRepository.save(registration);
        }

        if (notice != null) {
            billingService.notifyRegistration(registration, notice);
        }
    }

    private Semester findSemester(String id) {
        return semesterRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Semester not found."));
    }

    private SubjectOffering findOffering(String semesterId, String offeringId) {
        return offeringRepository.findById(offeringId)
                .filter(offering -> offering.getSemesterId().equals(semesterId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offering not found."));
    }

    private static void checkCurriculumEditable(Semester semester) {
        if (!semester.canEditCurriculum()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Curriculum can only change before the enrollment period opens.");
        }
    }

    /** The subject exists and is not offered twice; the professor is active. */
    private void checkOffering(String semesterId, OfferingRequest request, SubjectOffering current) {
        if (!subjectRepository.existsById(request.subjectId())) {
            throw new FieldErrorException(HttpStatus.BAD_REQUEST, "subjectId", "Subject not found.");
        }

        boolean subjectChanged = current == null || !current.getSubjectId().equals(request.subjectId());

        if (subjectChanged && offeringRepository.existsBySemesterIdAndSubjectId(semesterId, request.subjectId())) {
            throw new FieldErrorException(
                    HttpStatus.CONFLICT,
                    "subjectId",
                    "Subject already offered in this semester.");
        }

        if (professorRepository.findActiveProfessor(request.professorId()).isEmpty()) {
            throw new FieldErrorException(HttpStatus.BAD_REQUEST, "professorId", "Professor not found.");
        }
    }

    static SemesterResponse toResponse(Semester semester) {
        return new SemesterResponse(
                semester.getId(),
                semester.getYear(),
                semester.getTerm(),
                semester.getLabel(),
                semester.getEnrollmentStart(),
                semester.getEnrollmentEnd(),
                semester.getStatus(),
                semester.isEnrollmentOpen(LocalDate.now()),
                semester.getClosedAt());
    }
}
