package com.lucas.matriculas.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.lucas.matriculas.model.Student;

public interface StudentRepository extends MongoRepository<Student, String> {

    boolean existsByRegistrationNumber(String registrationNumber);

    boolean existsByCourseId(String courseId);
}
