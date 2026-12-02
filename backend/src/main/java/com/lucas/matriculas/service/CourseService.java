package com.lucas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.lucas.matriculas.dto.course.CourseRequest;
import com.lucas.matriculas.dto.course.CourseResponse;
import com.lucas.matriculas.repository.CourseRepository;
import com.lucas.matriculas.repository.StudentRepository;
import com.lucas.matriculas.repository.SubjectRepository;

/** Course records kept by the secretary. A course with students cannot be deleted. */
@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final StudentRepository studentRepository;

    public CourseService(
            CourseRepository courseRepository,
            SubjectRepository subjectRepository,
            StudentRepository studentRepository) {
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
        this.studentRepository = studentRepository;
    }

    public List<CourseResponse> list() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public CourseResponse get(String id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public CourseResponse create(CourseRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public CourseResponse update(String id, CourseRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public void delete(String id) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
