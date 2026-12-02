package com.lucas.matriculas.model;

import java.time.Instant;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import com.lucas.matriculas.enums.SemesterStatus;

/**
 * An academic semester (e.g. 2027/1) and its enrollment period. The offerings
 * of a semester (SubjectOffering) make up its curriculum.
 */
@Document(collection = "semesters")
@CompoundIndex(name = "year_term", def = "{'year': 1, 'term': 1}", unique = true)
public class Semester {

    @Id
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    private int year;

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    // 1 (first half of the year) or 2 (second half).
    private int term;

    public int getTerm() {
        return term;
    }

    public void setTerm(int term) {
        this.term = term;
    }

    private LocalDate enrollmentStart;

    public LocalDate getEnrollmentStart() {
        return enrollmentStart;
    }

    public void setEnrollmentStart(LocalDate enrollmentStart) {
        this.enrollmentStart = enrollmentStart;
    }

    private LocalDate enrollmentEnd;

    public LocalDate getEnrollmentEnd() {
        return enrollmentEnd;
    }

    public void setEnrollmentEnd(LocalDate enrollmentEnd) {
        this.enrollmentEnd = enrollmentEnd;
    }

    private SemesterStatus status = SemesterStatus.PLANNING;

    public SemesterStatus getStatus() {
        return status;
    }

    public void setStatus(SemesterStatus status) {
        this.status = status;
    }

    private Instant closedAt;

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    /** Display name, such as "2027/1". */
    public String getLabel() {
        return year + "/" + term;
    }

    /** The curriculum (offerings) can change only before enrollment opens. */
    public boolean canEditCurriculum() {
        return status == SemesterStatus.PLANNING;
    }

    /**
     * Opens the enrollment period. Allowed only while PLANNING and with the end
     * date after the start date.
     */
    public void openEnrollment(LocalDate start, LocalDate end) {
        if (status != SemesterStatus.PLANNING) {
            throw new IllegalStateException("Enrollment can only be opened while planning.");
        }

        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End date must be after start date.");
        }

        enrollmentStart = start;
        enrollmentEnd = end;
        status = SemesterStatus.ENROLLMENT_OPEN;
    }

    /** Whether students can enroll or cancel today. */
    public boolean isEnrollmentOpen(LocalDate today) {
        return status == SemesterStatus.ENROLLMENT_OPEN
                && !today.isBefore(enrollmentStart)
                && !today.isAfter(enrollmentEnd);
    }

    /** Closes the enrollment period. Allowed only while ENROLLMENT_OPEN. */
    public void close(Instant now) {
        if (status != SemesterStatus.ENROLLMENT_OPEN) {
            throw new IllegalStateException("Only an open enrollment period can be closed.");
        }

        status = SemesterStatus.CLOSED;
        closedAt = now;
    }
}
