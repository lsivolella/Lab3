package com.lucas.matriculas.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.lucas.matriculas.dto.course.CourseRequest;
import com.lucas.matriculas.dto.course.CourseResponse;
import com.lucas.matriculas.dto.subject.SubjectResponse;
import com.lucas.matriculas.model.Course;
import com.lucas.matriculas.model.Subject;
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
        List<Course> courses = courseRepository.findAll(Sort.by("name"));
        Map<String, Subject> subjects = subjectsById(courses.stream()
                .flatMap(course -> course.getSubjectIds().stream())
                .collect(Collectors.toSet()));

        return courses.stream()
                .map(course -> toResponse(course, subjects))
                .toList();
    }

    public CourseResponse get(String id) {
        Course course = findCourse(id);
        return toResponse(course, subjectsById(course.getSubjectIds()));
    }

    public CourseResponse create(CourseRequest request) {
        String name = request.name().trim();

        if (courseRepository.existsByName(name)) {
            throw duplicateName();
        }

        Course course = new Course();
        fill(course, name, request);

        return get(courseRepository.save(course).getId());
    }

    public CourseResponse update(String id, CourseRequest request) {
        Course course = findCourse(id);
        String name = request.name().trim();

        if (!name.equals(course.getName()) && courseRepository.existsByName(name)) {
            throw duplicateName();
        }

        fill(course, name, request);
        courseRepository.save(course);

        return get(id);
    }

    public void delete(String id) {
        Course course = findCourse(id);

        if (studentRepository.existsByCourseId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Course has students and cannot be deleted.");
        }

        courseRepository.delete(course);
    }

    private Course findCourse(String id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found."));
    }

    /** Sets name, credits and the subject list, which replaces the current one. */
    private void fill(Course course, String name, CourseRequest request) {
        Set<String> subjectIds = new LinkedHashSet<>(request.subjectIds() == null ? List.of() : request.subjectIds());

        if (subjectRepository.findAllById(subjectIds).size() != subjectIds.size()) {
            throw new FieldErrorException(HttpStatus.BAD_REQUEST, "subjectIds", "Subject not found.");
        }

        course.setName(name);
        course.setCredits(request.credits());
        course.setSubjectIds(new ArrayList<>());
        subjectIds.forEach(course::addSubject);
    }

    private Map<String, Subject> subjectsById(Collection<String> ids) {
        return subjectRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Subject::getId, Function.identity()));
    }

    private static CourseResponse toResponse(Course course, Map<String, Subject> subjects) {
        List<SubjectResponse> courseSubjects = course.getSubjectIds().stream()
                .map(subjects::get)
                .filter(subject -> subject != null)
                .sorted(Comparator.comparing(Subject::getCode))
                .map(SubjectService::toResponse)
                .toList();

        return new CourseResponse(course.getId(), course.getName(), course.getCredits(), courseSubjects);
    }

    private static FieldErrorException duplicateName() {
        return new FieldErrorException(HttpStatus.CONFLICT, "name", "Course name already registered.");
    }
}
