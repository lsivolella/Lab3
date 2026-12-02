package com.lucas.matriculas.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.lucas.matriculas.model.Professor;

public interface ProfessorRepository extends MongoRepository<Professor, String> {
}
