package com.lucas.matriculas.repository;

import java.util.Collection;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.lucas.matriculas.enums.SemesterStatus;
import com.lucas.matriculas.model.Semester;

public interface SemesterRepository extends MongoRepository<Semester, String> {

    boolean existsByYearAndTerm(int year, int term);

    /** At most one semester has its enrollment period open at a time. */
    Optional<Semester> findFirstByStatus(SemesterStatus status);

    /** Whether any of the semesters is still in progress (not closed). */
    boolean existsByIdInAndStatusNot(Collection<String> ids, SemesterStatus status);
}
