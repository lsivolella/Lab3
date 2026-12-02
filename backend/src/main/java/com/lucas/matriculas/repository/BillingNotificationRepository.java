package com.lucas.matriculas.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.lucas.matriculas.model.BillingNotification;

public interface BillingNotificationRepository extends MongoRepository<BillingNotification, String> {

    List<BillingNotification> findByStudentIdOrderBySentAtDesc(String studentId);
}
