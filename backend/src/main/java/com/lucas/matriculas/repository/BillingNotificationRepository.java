package com.lucas.matriculas.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.lucas.matriculas.model.BillingNotification;

public interface BillingNotificationRepository extends MongoRepository<BillingNotification, String> {

    List<BillingNotification> findByStudentIdOrderBySentAtDesc(String studentId);

    /** The notification in force for the student in the semester. */
    Optional<BillingNotification> findFirstByStudentIdAndSemesterIdOrderBySentAtDesc(
            String studentId,
            String semesterId);
}
