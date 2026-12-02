package com.lucas.matriculas.billing;

import com.lucas.matriculas.model.BillingNotification;

/**
 * Contract with the university billing system, which is external to the
 * enrollment system.
 */
public interface BillingGateway {

    void send(BillingNotification notification);
}
