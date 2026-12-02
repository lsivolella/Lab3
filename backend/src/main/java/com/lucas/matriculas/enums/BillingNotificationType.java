package com.lucas.matriculas.enums;

/** Event that triggered a notification to the billing system. */
public enum BillingNotificationType {
    /** The student confirmed the semester registration. */
    CONFIRMATION,
    /** A confirmed registration changed during the enrollment period. */
    UPDATE,
    /** The period was closed and some of the student's offerings were cancelled. */
    ADJUSTMENT
}
