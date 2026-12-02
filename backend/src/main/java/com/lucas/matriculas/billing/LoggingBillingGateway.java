package com.lucas.matriculas.billing;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.lucas.matriculas.model.BillingNotification;

/**
 * Prototype implementation: there is no real billing system, so each sent
 * notification is only written to the log (it is also stored in the
 * billing_notifications collection by BillingService).
 */
@Component
public class LoggingBillingGateway implements BillingGateway {

    private static final Logger log = LoggerFactory.getLogger(LoggingBillingGateway.class);

    @Override
    public void send(BillingNotification notification) {
        log.info(
                "Billing notification {}: student {}, semester {}, {} subject(s), total {}",
                notification.getType(),
                notification.getStudentId(),
                notification.getSemesterId(),
                notification.getItems().size(),
                notification.getTotalAmount());
    }
}
