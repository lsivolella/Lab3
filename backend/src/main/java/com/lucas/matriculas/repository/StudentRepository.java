package com.lucas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.lucas.matriculas.enums.Role;
import com.lucas.matriculas.model.Student;

/**
 * Students in the shared users collection. Spring Data does not restrict a
 * subtype repository to its subtype, so every lookup also filters by role;
 * use findAllStudents and findStudent instead of findAll and findById.
 */
public interface StudentRepository extends MongoRepository<Student, String> {

    List<Student> findByRoleOrderByNameAsc(Role role);

    Optional<Student> findByIdAndRole(String id, Role role);

    Optional<Student> findByRegistrationNumber(String registrationNumber);

    boolean existsByRegistrationNumber(String registrationNumber);

    boolean existsByCourseId(String courseId);

    /** Every student, deactivated ones included, by name. */
    default List<Student> findAllStudents() {
        return findByRoleOrderByNameAsc(Role.STUDENT);
    }

    Optional<Student> findByEmailAndRole(String email, Role role);

    /** The student logged in with this e-mail. */
    default Optional<Student> findStudentByEmail(String email) {
        return findByEmailAndRole(email, Role.STUDENT);
    }

    default Optional<Student> findStudent(String id) {
        return findByIdAndRole(id, Role.STUDENT);
    }
}
