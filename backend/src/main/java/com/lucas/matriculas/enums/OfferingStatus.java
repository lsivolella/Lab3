package com.lucas.matriculas.enums;

/**
 * Situation of a subject offered in a semester. OPEN and FULL apply while the
 * enrollment period is open; ACTIVE (at least 3 students) and CANCELLED are
 * decided when the period is closed.
 */
public enum OfferingStatus {
    OPEN,
    FULL,
    ACTIVE,
    CANCELLED
}
