package com.lucas.matriculas.enums;

/** Why an enrollment was cancelled. */
public enum CancellationReason {
    /** The student cancelled it during the enrollment period. */
    STUDENT_REQUEST,
    /** The offering had fewer than 3 students when the period was closed. */
    OFFERING_CANCELLED
}
