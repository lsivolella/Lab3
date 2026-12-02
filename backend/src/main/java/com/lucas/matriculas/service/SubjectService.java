package com.lucas.matriculas.service;

import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.lucas.matriculas.dto.subject.SubjectRequest;
import com.lucas.matriculas.dto.subject.SubjectResponse;
import com.lucas.matriculas.model.Course;
import com.lucas.matriculas.model.Subject;
import com.lucas.matriculas.repository.CourseRepository;
import com.lucas.matriculas.repository.SubjectOfferingRepository;
import com.lucas.matriculas.repository.SubjectRepository;

/** Subject records kept by the secretary. A subject already offered cannot be deleted. */
@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final SubjectOfferingRepository offeringRepository;
    private final CourseRepository courseRepository;

    public SubjectService(
            SubjectRepository subjectRepository,
            SubjectOfferingRepository offeringRepository,
            CourseRepository courseRepository) {
        this.subjectRepository = subjectRepository;
        this.offeringRepository = offeringRepository;
        this.courseRepository = courseRepository;
    }

    public List<SubjectResponse> list() {
        return subjectRepository.findAll(Sort.by("code")).stream()
                .map(SubjectService::toResponse)
                .toList();
    }

    public SubjectResponse get(String id) {
        return toResponse(findSubject(id));
    }

    public SubjectResponse create(SubjectRequest request) {
        String code = normalizeCode(request.code());

        if (subjectRepository.existsByCode(code)) {
            throw duplicateCode();
        }

        Subject subject = new Subject();
        fill(subject, code, request);

        return toResponse(subjectRepository.save(subject));
    }

    public SubjectResponse update(String id, SubjectRequest request) {
        Subject subject = findSubject(id);
        String code = normalizeCode(request.code());

        if (!code.equals(subject.getCode()) && subjectRepository.existsByCode(code)) {
            throw duplicateCode();
        }

        fill(subject, code, request);

        return toResponse(subjectRepository.save(subject));
    }

    /** Deletes a subject never offered and takes it out of the courses that include it. */
    public void delete(String id) {
        Subject subject = findSubject(id);

        if (offeringRepository.existsBySubjectId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Subject has been offered and cannot be deleted.");
        }

        List<Course> courses = courseRepository.findBySubjectIds(id);

        courses.forEach(course -> course.removeSubject(id));
        courseRepository.saveAll(courses);
        subjectRepository.delete(subject);
    }

    static SubjectResponse toResponse(Subject subject) {
        return new SubjectResponse(
                subject.getId(),
                subject.getCode(),
                subject.getName(),
                subject.getCredits(),
                subject.getPrice());
    }

    /** Codes are stored trimmed and in upper case, so "les101" and "LES101" are the same. */
    static String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private Subject findSubject(String id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subject not found."));
    }

    private static void fill(Subject subject, String code, SubjectRequest request) {
        subject.setCode(code);
        subject.setName(request.name().trim());
        subject.setCredits(request.credits());
        subject.setPrice(request.price().setScale(2, RoundingMode.HALF_UP));
    }

    private static FieldErrorException duplicateCode() {
        return new FieldErrorException(HttpStatus.CONFLICT, "code", "Subject code already registered.");
    }
}
