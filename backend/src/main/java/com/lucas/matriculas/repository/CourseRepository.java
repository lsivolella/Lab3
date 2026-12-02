package com.lucas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.lucas.matriculas.model.Course;

public interface CourseRepository extends MongoRepository<Course, String> {

    boolean existsByName(String name);

    Optional<Course> findByName(String name);

    /** Courses that include the subject. */
    List<Course> findBySubjectIds(String subjectId);
}
