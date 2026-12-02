package com.lucas.matriculas.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.lucas.matriculas.model.Subject;

public interface SubjectRepository extends MongoRepository<Subject, String> {

    boolean existsByCode(String code);
}
