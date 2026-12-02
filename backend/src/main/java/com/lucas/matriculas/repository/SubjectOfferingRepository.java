package com.lucas.matriculas.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.lucas.matriculas.model.SubjectOffering;

public interface SubjectOfferingRepository
        extends MongoRepository<SubjectOffering, String>, SubjectOfferingRepositoryCustom {

    List<SubjectOffering> findBySemesterId(String semesterId);

    List<SubjectOffering> findByProfessorId(String professorId);

    boolean existsBySemesterIdAndSubjectId(String semesterId, String subjectId);

    boolean existsBySubjectId(String subjectId);
}
