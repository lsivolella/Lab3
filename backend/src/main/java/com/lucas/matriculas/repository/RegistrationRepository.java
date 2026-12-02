package com.lucas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.lucas.matriculas.model.Registration;

public interface RegistrationRepository extends MongoRepository<Registration, String> {

    Optional<Registration> findByStudentIdAndSemesterId(String studentId, String semesterId);

    /** Registrations with an enrollment in the offering (its class list). */
    List<Registration> findByEnrollmentsOfferingId(String offeringId);

    /** All registrations of a semester, used when the period is closed. */
    List<Registration> findBySemesterId(String semesterId);

    /** Registrations of a student in every semester. */
    List<Registration> findByStudentId(String studentId);
}
