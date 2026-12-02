package com.lucas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.mongodb.core.mapping.FieldType;

import com.lucas.matriculas.enums.OfferingStatus;

/**
 * A subject offered in a semester, taught by one professor. The seat counter
 * (enrolledCount) and the OPEN/FULL switch are changed atomically in the
 * database by SubjectOfferingRepositoryCustom, never through setters.
 */
@Document(collection = "offerings")
@CompoundIndex(name = "semester_subject", def = "{'semesterId': 1, 'subjectId': 1}", unique = true)
public class SubjectOffering {

    public static final int MAX_STUDENTS = 60;
    public static final int MIN_STUDENTS = 3;

    @Id
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Field(targetType = FieldType.OBJECT_ID)
    private String semesterId;

    public String getSemesterId() {
        return semesterId;
    }

    public void setSemesterId(String semesterId) {
        this.semesterId = semesterId;
    }

    @Field(targetType = FieldType.OBJECT_ID)
    private String subjectId;

    public String getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(String subjectId) {
        this.subjectId = subjectId;
    }

    @Indexed
    @Field(targetType = FieldType.OBJECT_ID)
    private String professorId;

    public String getProfessorId() {
        return professorId;
    }

    public void setProfessorId(String professorId) {
        this.professorId = professorId;
    }

    private int enrolledCount;

    public int getEnrolledCount() {
        return enrolledCount;
    }

    public void setEnrolledCount(int enrolledCount) {
        this.enrolledCount = enrolledCount;
    }

    private OfferingStatus status = OfferingStatus.OPEN;

    public OfferingStatus getStatus() {
        return status;
    }

    public void setStatus(OfferingStatus status) {
        this.status = status;
    }

    public int remainingSeats() {
        return Math.max(0, MAX_STUDENTS - enrolledCount);
    }

    /** OPEN offerings accept new enrollments; FULL ones do not. */
    public boolean isAcceptingEnrollments() {
        return status == OfferingStatus.OPEN;
    }

    /**
     * Applied when the enrollment period closes: ACTIVE with at least
     * MIN_STUDENTS enrolled, CANCELLED otherwise. Returns the new status.
     */
    public OfferingStatus resolveEnrollmentPeriod() {
        status = enrolledCount >= MIN_STUDENTS ? OfferingStatus.ACTIVE : OfferingStatus.CANCELLED;
        return status;
    }
}
