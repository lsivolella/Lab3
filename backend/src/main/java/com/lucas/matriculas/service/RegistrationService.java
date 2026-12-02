package com.lucas.matriculas.service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.lucas.matriculas.dto.registration.EnrollmentRequest;
import com.lucas.matriculas.dto.registration.EnrollmentResponse;
import com.lucas.matriculas.dto.registration.RegistrationResponse;
import com.lucas.matriculas.dto.semester.OfferingResponse;
import com.lucas.matriculas.enums.BillingNotificationType;
import com.lucas.matriculas.enums.CancellationReason;
import com.lucas.matriculas.enums.EnrollmentType;
import com.lucas.matriculas.enums.SemesterStatus;
import com.lucas.matriculas.model.Enrollment;
import com.lucas.matriculas.model.Professor;
import com.lucas.matriculas.model.Registration;
import com.lucas.matriculas.model.Semester;
import com.lucas.matriculas.model.Student;
import com.lucas.matriculas.model.Subject;
import com.lucas.matriculas.model.SubjectOffering;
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
 *
 * <p>The student's current semester is the one with the period open; when
 * none is open, the last closed one, so the student sees which subjects
 * became active or were cancelled.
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
    private final OfferingMapper offeringMapper;

    public RegistrationService(
            StudentRepository studentRepository,
            SemesterRepository semesterRepository,
            SubjectOfferingRepository offeringRepository,
            SubjectRepository subjectRepository,
            ProfessorRepository professorRepository,
            RegistrationRepository registrationRepository,
            BillingService billingService,
            OfferingMapper offeringMapper) {
        this.studentRepository = studentRepository;
        this.semesterRepository = semesterRepository;
        this.offeringRepository = offeringRepository;
        this.subjectRepository = subjectRepository;
        this.professorRepository = professorRepository;
        this.registrationRepository = registrationRepository;
        this.billingService = billingService;
        this.offeringMapper = offeringMapper;
    }

    /** Offerings of the student's current semester (US11). */
    public List<OfferingResponse> listAvailableOfferings() {
        return offeringMapper.toResponses(offeringRepository.findBySemesterId(currentSemester().getId()));
    }

    /** The registration in the current semester; empty if the student has none yet (US14). */
    public RegistrationResponse getMyRegistration(String studentEmail) {
        Student student = findStudent(studentEmail);
        Semester semester = currentSemester();

        return toResponse(semester, findOrStart(student, semester));
    }

    /** Enrolls in an offering of the open semester, taking one of its seats (US12). */
    public RegistrationResponse enroll(String studentEmail, EnrollmentRequest request) {
        Student student = findStudent(studentEmail);
        Semester semester = openSemester();
        SubjectOffering offering = findOffering(semester, request.offeringId());
        Subject subject = subjectRepository.findById(offering.getSubjectId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found."));

        Registration registration = findOrStart(student, semester);
        Instant now = Instant.now();

        // Limits and duplicates are checked before taking the seat.
        rule(() -> registration.enroll(offering, subject, request.type(), now));

        if (!offeringRepository.reserveSeat(offering.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Offering is full.");
        }

        Registration saved;

        try {
            saved = save(registration);
        } catch (RuntimeException e) {
            offeringRepository.releaseSeat(offering.getId());
            throw e;
        }

        billIfConfirmed(saved);
        return toResponse(semester, saved);
    }

    /** Cancels an enrollment of the open semester, freeing its seat (US13). */
    public RegistrationResponse cancel(String studentEmail, String offeringId) {
        Student student = findStudent(studentEmail);
        Semester semester = openSemester();

        Registration registration = registrationRepository
                .findByStudentIdAndSemesterId(student.getId(), semester.getId())
                .filter(found -> found.findActive(offeringId).isPresent())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Enrollment not found."));

        registration.cancel(offeringId, CancellationReason.STUDENT_REQUEST, Instant.now());
        Registration saved = save(registration);
        offeringRepository.releaseSeat(offeringId);

        billIfConfirmed(saved);
        return toResponse(semester, saved);
    }

    /** Confirms the registration of the open semester and notifies billing (US15). */
    public RegistrationResponse confirm(String studentEmail) {
        Student student = findStudent(studentEmail);
        Semester semester = openSemester();

        Registration registration = registrationRepository
                .findByStudentIdAndSemesterId(student.getId(), semester.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Registration has no active enrollments."));

        rule(() -> registration.confirm(Instant.now()));
        Registration saved = save(registration);

        billingService.notifyRegistration(saved, BillingNotificationType.CONFIRMATION);
        return toResponse(semester, saved);
    }

    private Student findStudent(String email) {
        return studentRepository.findStudentByEmail(email)
                .filter(Student::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found."));
    }

    /** The semester with the period open, else the most recent closed one. */
    private Semester currentSemester() {
        return semesterRepository.findFirstByStatus(SemesterStatus.ENROLLMENT_OPEN)
                .or(() -> semesterRepository.findAll().stream()
                        .filter(semester -> semester.getStatus() == SemesterStatus.CLOSED)
                        .max(Comparator.comparing(Semester::getYear).thenComparing(Semester::getTerm)))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No enrollment period has been opened yet."));
    }

    /** The semester whose period is open today; changes are refused otherwise. */
    private Semester openSemester() {
        return semesterRepository.findFirstByStatus(SemesterStatus.ENROLLMENT_OPEN)
                .filter(semester -> semester.isEnrollmentOpen(LocalDate.now()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Enrollment period is not open."));
    }

    private SubjectOffering findOffering(Semester semester, String offeringId) {
        return offeringRepository.findById(offeringId)
                .filter(offering -> offering.getSemesterId().equals(semester.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Offering not found."));
    }

    /** The saved registration, or a new one (not saved until the first enrollment). */
    private Registration findOrStart(Student student, Semester semester) {
        return registrationRepository.findByStudentIdAndSemesterId(student.getId(), semester.getId())
                .orElseGet(() -> {
                    Registration registration = new Registration();
                    registration.setStudentId(student.getId());
                    registration.setSemesterId(semester.getId());
                    registration.setCreatedAt(Instant.now());
                    return registration;
                });
    }

    /** Saves, refusing a change made at the same time by another request. */
    private Registration save(Registration registration) {
        try {
            return registrationRepository.save(registration);
        } catch (OptimisticLockingFailureException | DuplicateKeyException e) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Registration changed at the same time. Try again.");
        }
    }

    private void billIfConfirmed(Registration registration) {
        if (registration.isConfirmed()) {
            billingService.notifyRegistration(registration, BillingNotificationType.UPDATE);
        }
    }

    /** Runs a domain rule; its refusal becomes a 409 with the rule's message. */
    private static <T> T rule(Supplier<T> action) {
        try {
            return action.get();
        } catch (IllegalStateException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    private static void rule(Runnable action) {
        rule(() -> {
            action.run();
            return null;
        });
    }

    private RegistrationResponse toResponse(Semester semester, Registration registration) {
        List<Enrollment> enrollments = registration.getEnrollments();
        Map<String, SubjectOffering> offerings = byId(
                offeringRepository.findAllById(ids(enrollments, Enrollment::getOfferingId)),
                SubjectOffering::getId);
        Map<String, Professor> professors = byId(
                professorRepository.findAllById(offerings.values().stream()
                        .map(SubjectOffering::getProfessorId)
                        .collect(Collectors.toSet())),
                Professor::getId);

        List<EnrollmentResponse> items = enrollments.stream()
                // Active first, then by subject code.
                .sorted(Comparator.comparing((Enrollment enrollment) -> !enrollment.isActive())
                        .thenComparing(Enrollment::getSubjectCode))
                .map(enrollment -> {
                    SubjectOffering offering = offerings.get(enrollment.getOfferingId());
                    Professor professor = offering == null ? null : professors.get(offering.getProfessorId());

                    return new EnrollmentResponse(
                            enrollment.getOfferingId(),
                            enrollment.getSubjectCode(),
                            enrollment.getSubjectName(),
                            enrollment.getCredits(),
                            enrollment.getPrice(),
                            professor == null ? null : professor.getName(),
                            enrollment.getType(),
                            enrollment.getStatus(),
                            enrollment.getCancellationReason(),
                            offering == null ? null : offering.getStatus(),
                            enrollment.getEnrolledAt(),
                            enrollment.getCancelledAt());
                })
                .toList();

        return new RegistrationResponse(
                registration.getId(),
                SemesterService.toResponse(semester),
                items,
                registration.countActive(EnrollmentType.MANDATORY),
                EnrollmentType.MANDATORY.getLimit(),
                registration.countActive(EnrollmentType.ELECTIVE),
                EnrollmentType.ELECTIVE.getLimit(),
                registration.totalCredits(),
                registration.totalAmount(),
                registration.getConfirmedAt(),
                registration.getId() == null
                        ? null
                        : billingService.lastSentAt(registration.getStudentId(), semester.getId()).orElse(null));
    }

    private static List<String> ids(List<Enrollment> enrollments, Function<Enrollment, String> id) {
        return enrollments.stream().map(id).distinct().toList();
    }

    private static <T> Map<String, T> byId(List<T> documents, Function<T, String> id) {
        return documents.stream().collect(Collectors.toMap(id, Function.identity()));
    }
}
