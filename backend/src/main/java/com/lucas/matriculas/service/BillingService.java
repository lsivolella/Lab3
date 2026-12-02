package com.lucas.matriculas.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.lucas.matriculas.billing.BillingGateway;
import com.lucas.matriculas.dto.billing.BillingNotificationResponse;
import com.lucas.matriculas.enums.BillingNotificationType;
import com.lucas.matriculas.model.BillingNotification;
import com.lucas.matriculas.model.Registration;
import com.lucas.matriculas.repository.BillingNotificationRepository;

/** Builds, stores and sends the notifications to the billing system. */
@Service
public class BillingService {

    private final BillingNotificationRepository notificationRepository;
    private final BillingGateway billingGateway;

    public BillingService(BillingNotificationRepository notificationRepository, BillingGateway billingGateway) {
        this.notificationRepository = notificationRepository;
        this.billingGateway = billingGateway;
    }

    /**
     * Stores the notification with the registration's active subjects and
     * sends it; it replaces the previous one of the student in the semester.
     */
    public BillingNotification notifyRegistration(Registration registration, BillingNotificationType type) {
        BillingNotification notification = notificationRepository.save(
                BillingNotification.from(registration, type, Instant.now()));
        billingGateway.send(notification);
        return notification;
    }

    /** Every notification of the student, the most recent first. */
    public List<BillingNotificationResponse> listByStudent(String studentId) {
        return notificationRepository.findByStudentIdOrderBySentAtDesc(studentId).stream()
                .map(BillingService::toResponse)
                .toList();
    }

    /** When the notification in force for the student in the semester was sent. */
    public Optional<Instant> lastSentAt(String studentId, String semesterId) {
        return notificationRepository
                .findFirstByStudentIdAndSemesterIdOrderBySentAtDesc(studentId, semesterId)
                .map(BillingNotification::getSentAt);
    }

    private static BillingNotificationResponse toResponse(BillingNotification notification) {
        return new BillingNotificationResponse(
                notification.getId(),
                notification.getSemesterId(),
                notification.getType(),
                notification.getItems().stream()
                        .map(item -> new BillingNotificationResponse.Item(
                                item.getSubjectCode(),
                                item.getSubjectName(),
                                item.getCredits(),
                                item.getPrice()))
                        .toList(),
                notification.getTotalAmount(),
                notification.getSentAt());
    }
}
