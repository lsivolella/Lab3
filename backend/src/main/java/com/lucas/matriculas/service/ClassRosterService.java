package com.lucas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.lucas.matriculas.dto.registration.EnrolledStudentResponse;
import com.lucas.matriculas.dto.semester.OfferingResponse;
import com.lucas.matriculas.repository.RegistrationRepository;
import com.lucas.matriculas.repository.StudentRepository;
import com.lucas.matriculas.repository.SubjectOfferingRepository;
import com.lucas.matriculas.repository.UserRepository;

/**
 * Class lists: the students enrolled in each offering. Professors see only
 * the offerings they teach; the secretary sees all of them.
 */
@Service
public class ClassRosterService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final SubjectOfferingRepository offeringRepository;
    private final RegistrationRepository registrationRepository;

    public ClassRosterService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            SubjectOfferingRepository offeringRepository,
            RegistrationRepository registrationRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.offeringRepository = offeringRepository;
        this.registrationRepository = registrationRepository;
    }

    public List<OfferingResponse> listMyOfferings(String professorEmail) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<EnrolledStudentResponse> listStudents(String offeringId, String requesterEmail) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
