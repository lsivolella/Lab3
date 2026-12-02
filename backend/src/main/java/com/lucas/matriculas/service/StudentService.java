package com.lucas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.lucas.matriculas.dto.student.StudentRequest;
import com.lucas.matriculas.dto.student.StudentResponse;
import com.lucas.matriculas.repository.CourseRepository;
import com.lucas.matriculas.repository.RegistrationRepository;
import com.lucas.matriculas.repository.StudentRepository;
import com.lucas.matriculas.repository.UserRepository;

/**
 * Student accounts created by the secretary with an initial password. Email
 * and registration number are unique; a student with registrations is
 * deactivated instead of deleted.
 */
@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final RegistrationRepository registrationRepository;

    public StudentService(
            StudentRepository studentRepository,
            UserRepository userRepository,
            CourseRepository courseRepository,
            RegistrationRepository registrationRepository) {
        this.studentRepository = studentRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.registrationRepository = registrationRepository;
    }

    public List<StudentResponse> list() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public StudentResponse get(String id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public StudentResponse create(StudentRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public StudentResponse update(String id, StudentRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void delete(String id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
