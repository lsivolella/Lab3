package com.lucas.matriculas.service;

import java.util.List;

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

    public BillingNotification notifyRegistration(Registration registration, BillingNotificationType type) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<BillingNotificationResponse> listByStudent(String studentId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
