package com.lucas.matriculas.service;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.lucas.matriculas.dto.professor.ProfessorRequest;
import com.lucas.matriculas.dto.professor.ProfessorResponse;
import com.lucas.matriculas.enums.Role;
import com.lucas.matriculas.enums.SemesterStatus;
import com.lucas.matriculas.model.Professor;
import com.lucas.matriculas.model.SubjectOffering;
import com.lucas.matriculas.repository.ProfessorRepository;
import com.lucas.matriculas.repository.SemesterRepository;
import com.lucas.matriculas.repository.SubjectOfferingRepository;

/**
 * Professor accounts created by the secretary with an initial password. A
 * professor who teaches an offering of a semester in progress cannot be
 * deleted; one who taught only in closed semesters is deactivated, so the
 * past offerings keep their professor.
 */
@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;
    private final UserService userService;
    private final SubjectOfferingRepository offeringRepository;
    private final SemesterRepository semesterRepository;

    public ProfessorService(
            ProfessorRepository professorRepository,
            UserService userService,
            SubjectOfferingRepository offeringRepository,
            SemesterRepository semesterRepository) {
        this.professorRepository = professorRepository;
        this.userService = userService;
        this.offeringRepository = offeringRepository;
        this.semesterRepository = semesterRepository;
    }

    /** Active professors, by name. */
    public List<ProfessorResponse> list() {
        return professorRepository.findActiveProfessors().stream()
                .map(ProfessorService::toResponse)
                .toList();
    }

    public ProfessorResponse get(String id) {
        return toResponse(findProfessor(id));
    }

    public ProfessorResponse create(ProfessorRequest request) {
        Professor professor = new Professor();

        professor.setRole(Role.PROFESSOR);
        userService.applyAccount(professor, request.name(), request.email(), request.password(), Instant.now());

        return toResponse(professorRepository.save(professor));
    }

    public ProfessorResponse update(String id, ProfessorRequest request) {
        Professor professor = findProfessor(id);

        userService.applyAccount(professor, request.name(), request.email(), request.password(), Instant.now());

        return toResponse(professorRepository.save(professor));
    }

    public void delete(String id) {
        Professor professor = findProfessor(id);
        Set<String> semesterIds = offeringRepository.findByProfessorId(id).stream()
                .map(SubjectOffering::getSemesterId)
                .collect(Collectors.toSet());

        if (semesterIds.isEmpty()) {
            professorRepository.delete(professor);
            return;
        }

        if (semesterRepository.existsByIdInAndStatusNot(semesterIds, SemesterStatus.CLOSED)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Professor teaches in a semester in progress and cannot be deleted.");
        }

        professor.deactivate(Instant.now());
        professorRepository.save(professor);
    }

    private Professor findProfessor(String id) {
        return professorRepository.findActiveProfessor(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Professor not found."));
    }

    static ProfessorResponse toResponse(Professor professor) {
        return new ProfessorResponse(professor.getId(), professor.getName(), professor.getEmail());
    }
}
