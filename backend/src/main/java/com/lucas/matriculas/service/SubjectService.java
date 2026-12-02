package com.lucas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.lucas.matriculas.dto.subject.SubjectRequest;
import com.lucas.matriculas.dto.subject.SubjectResponse;
import com.lucas.matriculas.repository.SubjectOfferingRepository;
import com.lucas.matriculas.repository.SubjectRepository;

/** Subject records kept by the secretary. A subject already offered cannot be deleted. */
@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final SubjectOfferingRepository offeringRepository;

    public SubjectService(SubjectRepository subjectRepository, SubjectOfferingRepository offeringRepository) {
        this.subjectRepository = subjectRepository;
        this.offeringRepository = offeringRepository;
    }

    public List<SubjectResponse> list() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public SubjectResponse get(String id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public SubjectResponse create(SubjectRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public SubjectResponse update(String id, SubjectRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void delete(String id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
