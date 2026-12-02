package com.lucas.matriculas.service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.lucas.matriculas.dto.student.StudentRequest;
import com.lucas.matriculas.dto.student.StudentResponse;
import com.lucas.matriculas.enums.Role;
import com.lucas.matriculas.enums.SemesterStatus;
import com.lucas.matriculas.model.Course;
import com.lucas.matriculas.model.Registration;
import com.lucas.matriculas.model.Student;
import com.lucas.matriculas.repository.CourseRepository;
import com.lucas.matriculas.repository.RegistrationRepository;
import com.lucas.matriculas.repository.SemesterRepository;
import com.lucas.matriculas.repository.StudentRepository;

/**
 * Student accounts created by the secretary with an initial password. Email
 * and registration number are unique. A student with registrations is
 * deactivated instead of deleted, and one registered in a semester in progress
 * cannot be removed at all (the enrollments hold seats).
 */
@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserService userService;
    private final CourseRepository courseRepository;
    private final RegistrationRepository registrationRepository;
    private final SemesterRepository semesterRepository;

    public StudentService(
            StudentRepository studentRepository,
            UserService userService,
            CourseRepository courseRepository,
            RegistrationRepository registrationRepository,
            SemesterRepository semesterRepository) {
        this.studentRepository = studentRepository;
        this.userService = userService;
        this.courseRepository = courseRepository;
        this.registrationRepository = registrationRepository;
        this.semesterRepository = semesterRepository;
    }

    /** Every student, deactivated ones included (marked as inactive), by name. */
    public List<StudentResponse> list() {
        List<Student> students = studentRepository.findAllStudents();
        Map<String, String> courseNames = courseRepository
                .findAllById(students.stream().map(Student::getCourseId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(Course::getId, Course::getName));

        return students.stream()
                .map(student -> toResponse(student, courseNames.get(student.getCourseId())))
                .toList();
    }

    public StudentResponse get(String id) {
        return toResponse(findStudent(id));
    }

    public StudentResponse create(StudentRequest request) {
        Student student = new Student();

        student.setRole(Role.STUDENT);
        fill(student, request);

        return toResponse(studentRepository.save(student));
    }

    public StudentResponse update(String id, StudentRequest request) {
        Student student = findStudent(id);

        if (!student.isActive()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Student account is deactivated.");
        }

        fill(student, request);

        return toResponse(studentRepository.save(student));
    }

    public void delete(String id) {
        Student student = findStudent(id);

        if (!student.isActive()) {
            return;
        }

        Set<String> semesterIds = registrationRepository.findByStudentId(id).stream()
                .map(Registration::getSemesterId)
                .collect(Collectors.toSet());

        if (semesterIds.isEmpty()) {
            studentRepository.delete(student);
            return;
        }

        if (semesterRepository.existsByIdInAndStatusNot(semesterIds, SemesterStatus.CLOSED)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Student is registered in a semester in progress and cannot be deleted.");
        }

        student.deactivate(Instant.now());
        studentRepository.save(student);
    }

    private Student findStudent(String id) {
        return studentRepository.findStudent(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found."));
    }

    private void fill(Student student, StudentRequest request) {
        String registrationNumber = request.registrationNumber().trim();

        studentRepository.findByRegistrationNumber(registrationNumber)
                .filter(owner -> student.getId() == null || !owner.getId().equals(student.getId()))
                .ifPresent(owner -> {
                    throw new FieldErrorException(
                            HttpStatus.CONFLICT,
                            "registrationNumber",
                            "Registration number already registered.");
                });

        if (!courseRepository.existsById(request.courseId())) {
            throw new FieldErrorException(HttpStatus.BAD_REQUEST, "courseId", "Course not found.");
        }

        userService.applyAccount(student, request.name(), request.email(), request.password(), Instant.now());
        student.setRegistrationNumber(registrationNumber);
        student.setCourseId(request.courseId());
    }

    private StudentResponse toResponse(Student student) {
        String courseName = courseRepository.findById(student.getCourseId())
                .map(Course::getName)
                .orElse(null);

        return toResponse(student, courseName);
    }

    private static StudentResponse toResponse(Student student, String courseName) {
        return new StudentResponse(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getRegistrationNumber(),
                student.getCourseId(),
                courseName,
                student.isActive());
    }
}
