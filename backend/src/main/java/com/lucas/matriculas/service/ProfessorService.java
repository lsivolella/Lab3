package com.lucas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.lucas.matriculas.dto.professor.ProfessorRequest;
import com.lucas.matriculas.dto.professor.ProfessorResponse;
import com.lucas.matriculas.repository.ProfessorRepository;
import com.lucas.matriculas.repository.SubjectOfferingRepository;
import com.lucas.matriculas.repository.UserRepository;

/**
 * Professor accounts created by the secretary with an initial password. A
 * professor who teaches an offering of the current semester cannot be deleted.
 */
@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;
    private final UserRepository userRepository;
    private final SubjectOfferingRepository offeringRepository;

    public ProfessorService(
            ProfessorRepository professorRepository,
            UserRepository userRepository,
            SubjectOfferingRepository offeringRepository) {
        this.professorRepository = professorRepository;
        this.userRepository = userRepository;
        this.offeringRepository = offeringRepository;
    }

    public List<ProfessorResponse> list() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public ProfessorResponse get(String id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public ProfessorResponse create(ProfessorRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public ProfessorResponse update(String id, ProfessorRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void delete(String id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
