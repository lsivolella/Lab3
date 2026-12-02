package com.lucas.matriculas.enums;

/**
 * Life cycle of a semester: the curriculum is built while PLANNING, students
 * enroll while ENROLLMENT_OPEN, and CLOSED is final.
 */
public enum SemesterStatus {
    PLANNING,
    ENROLLMENT_OPEN,
    CLOSED
}
