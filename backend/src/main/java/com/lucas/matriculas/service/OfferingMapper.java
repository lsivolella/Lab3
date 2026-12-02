package com.lucas.matriculas.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.lucas.matriculas.dto.semester.OfferingResponse;
import com.lucas.matriculas.model.Semester;
import com.lucas.matriculas.model.Subject;
import com.lucas.matriculas.model.SubjectOffering;
import com.lucas.matriculas.model.User;
import com.lucas.matriculas.repository.SemesterRepository;
import com.lucas.matriculas.repository.SubjectRepository;
import com.lucas.matriculas.repository.UserRepository;

/**
 * Builds OfferingResponse with the semester, subject and professor of each
 * offering, loading each kind of document in a single query. Shared by the
 * secretary (curriculum), the students (available offerings) and the
 * professors (their classes).
 */
@Component
public class OfferingMapper {

    private final SemesterRepository semesterRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;

    public OfferingMapper(
            SemesterRepository semesterRepository,
            SubjectRepository subjectRepository,
            UserRepository userRepository) {
        this.semesterRepository = semesterRepository;
        this.subjectRepository = subjectRepository;
        this.userRepository = userRepository;
    }

    /** The offerings ordered by subject code. */
    public List<OfferingResponse> toResponses(List<SubjectOffering> offerings) {
        Map<String, Semester> semesters = byId(semesterRepository.findAllById(
                ids(offerings, SubjectOffering::getSemesterId)), Semester::getId);
        Map<String, Subject> subjects = byId(subjectRepository.findAllById(
                ids(offerings, SubjectOffering::getSubjectId)), Subject::getId);
        Map<String, User> professors = byId(userRepository.findAllById(
                ids(offerings, SubjectOffering::getProfessorId)), User::getId);

        return offerings.stream()
                .map(offering -> toResponse(
                        offering,
                        semesters.get(offering.getSemesterId()),
                        subjects.get(offering.getSubjectId()),
                        professors.get(offering.getProfessorId())))
                .sorted(Comparator.comparing(OfferingResponse::subjectCode,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
    }

    public OfferingResponse toResponse(SubjectOffering offering) {
        return toResponses(List.of(offering)).getFirst();
    }

    private static OfferingResponse toResponse(
            SubjectOffering offering,
            Semester semester,
            Subject subject,
            User professor) {
        return new OfferingResponse(
                offering.getId(),
                offering.getSemesterId(),
                semester == null ? null : semester.getLabel(),
                offering.getSubjectId(),
                subject == null ? null : subject.getCode(),
                subject == null ? null : subject.getName(),
                subject == null ? 0 : subject.getCredits(),
                subject == null ? null : subject.getPrice(),
                offering.getProfessorId(),
                professor == null ? null : professor.getName(),
                offering.getEnrolledCount(),
                offering.remainingSeats(),
                offering.getStatus());
    }

    private static Set<String> ids(List<SubjectOffering> offerings, Function<SubjectOffering, String> id) {
        return offerings.stream().map(id).filter(value -> value != null).collect(Collectors.toSet());
    }

    private static <T> Map<String, T> byId(List<T> documents, Function<T, String> id) {
        return documents.stream().collect(Collectors.toMap(id, Function.identity()));
    }
}
