package com.lucas.matriculas.model;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import com.lucas.matriculas.enums.CancellationReason;
import com.lucas.matriculas.enums.EnrollmentStatus;
import com.lucas.matriculas.enums.EnrollmentType;

/**
 * Enrollment of a student in one offering. Embedded in Registration (no
 * collection of its own). Code, name, credits and price are copied from the
 * subject when the student enrolls, so later price changes do not alter what
 * was billed.
 */
public class Enrollment {

    @Field(targetType = FieldType.OBJECT_ID)
    private String offeringId;

    public String getOfferingId() {
        return offeringId;
    }

    public void setOfferingId(String offeringId) {
        this.offeringId = offeringId;
    }

    @Field(targetType = FieldType.OBJECT_ID)
    private String subjectId;

    public String getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(String subjectId) {
        this.subjectId = subjectId;
    }

    private String subjectCode;

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    private String subjectName;

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    private int credits;

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    private BigDecimal price;

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    private EnrollmentType type;

    public EnrollmentType getType() {
        return type;
    }

    public void setType(EnrollmentType type) {
        this.type = type;
    }

    private EnrollmentStatus status = EnrollmentStatus.ACTIVE;

    public EnrollmentStatus getStatus() {
        return status;
    }

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }

    private CancellationReason cancellationReason;

    public CancellationReason getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(CancellationReason cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    private Instant enrolledAt;

    public Instant getEnrolledAt() {
        return enrolledAt;
    }

    public void setEnrolledAt(Instant enrolledAt) {
        this.enrolledAt = enrolledAt;
    }

    private Instant cancelledAt;

    public Instant getCancelledAt() {
        return cancelledAt;
    }

    public void setCancelledAt(Instant cancelledAt) {
        this.cancelledAt = cancelledAt;
    }

    public boolean isActive() {
        return status == EnrollmentStatus.ACTIVE;
    }

    public void cancel(CancellationReason reason, Instant now) {
        if (!isActive()) {
            throw new IllegalStateException("Enrollment is already cancelled.");
        }

        status = EnrollmentStatus.CANCELLED;
        cancellationReason = reason;
        cancelledAt = now;
    }
}
