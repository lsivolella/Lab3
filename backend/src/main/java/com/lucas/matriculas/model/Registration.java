package com.lucas.matriculas.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import com.lucas.matriculas.enums.CancellationReason;
import com.lucas.matriculas.enums.EnrollmentType;

/**
 * A student's registration in a semester ("matrícula do semestre"). Holds all
 * the student's enrollments for that semester, so the limits of 4 mandatory and
 * 2 elective subjects are checked in a single document.
 */
@Document(collection = "registrations")
@CompoundIndexes({
        @CompoundIndex(name = "student_semester", def = "{'studentId': 1, 'semesterId': 1}", unique = true),
        @CompoundIndex(name = "enrollment_offering", def = "{'enrollments.offeringId': 1}")
})
public class Registration {

    @Id
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Field(targetType = FieldType.OBJECT_ID)
    private String studentId;

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    @Field(targetType = FieldType.OBJECT_ID)
    private String semesterId;

    public String getSemesterId() {
        return semesterId;
    }

    public void setSemesterId(String semesterId) {
        this.semesterId = semesterId;
    }

    private List<Enrollment> enrollments = new ArrayList<>();

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }

    public void setEnrollments(List<Enrollment> enrollments) {
        this.enrollments = enrollments;
    }

    // Set when the student confirms; from then on every change is billed.
    private Instant confirmedAt;

    public Instant getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(Instant confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    private Instant createdAt;

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    private Instant updatedAt;

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isConfirmed() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public List<Enrollment> activeEnrollments() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public int countActive(EnrollmentType type) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public Optional<Enrollment> findActive(String offeringId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /**
     * Adds an active enrollment in the offering. Refuses a subject the student
     * is already enrolled in and a type whose limit was reached
     * (countActive(type) >= type.getLimit()).
     */
    public Enrollment enroll(SubjectOffering offering, Subject subject, EnrollmentType type, Instant now) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Cancels the active enrollment in the offering, recording the reason. */
    public Enrollment cancel(String offeringId, CancellationReason reason, Instant now) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Confirms the registration. Requires at least one active enrollment. */
    public void confirm(Instant now) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Sum of the credits of the active enrollments. */
    public int totalCredits() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Sum of the prices of the active enrollments. */
    public BigDecimal totalAmount() {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
