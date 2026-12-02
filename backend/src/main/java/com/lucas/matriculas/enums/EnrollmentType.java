package com.lucas.matriculas.enums;

/**
 * Kind of enrollment chosen by the student: first option (mandatory) or
 * alternative (elective), each with its own limit per semester.
 */
public enum EnrollmentType {
    MANDATORY(4),
    ELECTIVE(2);

    private final int limit;

    EnrollmentType(int limit) {
        this.limit = limit;
    }

    /** Maximum number of active enrollments of this type in one semester. */
    public int getLimit() {
        return limit;
    }
}
