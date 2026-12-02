package com.lucas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.lucas.matriculas.enums.Role;
import com.lucas.matriculas.model.Professor;

/**
 * Professors in the shared users collection. Spring Data does not restrict a
 * subtype repository to its subtype, so every lookup also filters by role;
 * use findActiveProfessors and findActiveProfessor instead of findAll and
 * findById.
 */
public interface ProfessorRepository extends MongoRepository<Professor, String> {

    List<Professor> findByRoleAndDeletedAtIsNullOrderByNameAsc(Role role);

    Optional<Professor> findByIdAndRoleAndDeletedAtIsNull(String id, Role role);

    /** Professors who can still log in and teach, by name. */
    default List<Professor> findActiveProfessors() {
        return findByRoleAndDeletedAtIsNullOrderByNameAsc(Role.PROFESSOR);
    }

    default Optional<Professor> findActiveProfessor(String id) {
        return findByIdAndRoleAndDeletedAtIsNull(id, Role.PROFESSOR);
    }
}
