package com.lucas.matriculas.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.lucas.matriculas.enums.BillingNotificationType;
import com.lucas.matriculas.enums.CancellationReason;
import com.lucas.matriculas.enums.EnrollmentStatus;
import com.lucas.matriculas.enums.EnrollmentType;
import com.lucas.matriculas.enums.OfferingStatus;

class RegistrationTests {

    private static final Instant NOW = Instant.parse("2027-02-01T12:00:00Z");

    private int next;

    /** An open offering of a new subject (4 credits, R$ 500.00). */
    private SubjectOffering offering() {
        next++;
        SubjectOffering offering = new SubjectOffering();
        offering.setId("offering" + next);
        offering.setSubjectId("subject" + next);
        return offering;
    }

    private static Subject subjectOf(SubjectOffering offering) {
        Subject subject = new Subject();
        subject.setId(offering.getSubjectId());
        subject.setCode("S" + offering.getSubjectId().replace("subject", ""));
        subject.setName("Disciplina");
        subject.setCredits(4);
        subject.setPrice(new BigDecimal("500.00"));
        return subject;
    }

    private static Enrollment enroll(Registration registration, SubjectOffering offering, EnrollmentType type) {
        return registration.enroll(offering, subjectOf(offering), type, NOW);
    }

    @Test
    void enrollingCopiesTheSubjectAndCountsByType() {
        Registration registration = new Registration();
        SubjectOffering offering = offering();

        Enrollment enrollment = enroll(registration, offering, EnrollmentType.MANDATORY);

        assertThat(enrollment.getSubjectCode()).isEqualTo("S1");
        assertThat(enrollment.getPrice()).isEqualByComparingTo("500.00");
        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
        assertThat(enrollment.getEnrolledAt()).isEqualTo(NOW);
        assertThat(registration.countActive(EnrollmentType.MANDATORY)).isEqualTo(1);
        assertThat(registration.countActive(EnrollmentType.ELECTIVE)).isZero();
        assertThat(registration.findActive(offering.getId())).contains(enrollment);
    }

    @Test
    void sameSubjectCannotBeTakenTwice() {
        Registration registration = new Registration();
        SubjectOffering offering = offering();
        enroll(registration, offering, EnrollmentType.MANDATORY);

        assertThatThrownBy(() -> enroll(registration, offering, EnrollmentType.ELECTIVE))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Already enrolled in this subject.");
    }

    @Test
    void allowsFourMandatoryAndTwoElectiveSubjects() {
        Registration registration = new Registration();

        for (int i = 0; i < 4; i++) {
            enroll(registration, offering(), EnrollmentType.MANDATORY);
        }
        enroll(registration, offering(), EnrollmentType.ELECTIVE);
        enroll(registration, offering(), EnrollmentType.ELECTIVE);

        assertThatThrownBy(() -> enroll(registration, offering(), EnrollmentType.MANDATORY))
                .hasMessage("Mandatory enrollment limit reached.");
        assertThatThrownBy(() -> enroll(registration, offering(), EnrollmentType.ELECTIVE))
                .hasMessage("Elective enrollment limit reached.");
    }

    @Test
    void fullOfferingRefusesEnrollments() {
        SubjectOffering offering = offering();
        offering.setStatus(OfferingStatus.FULL);

        assertThatThrownBy(() -> enroll(new Registration(), offering, EnrollmentType.MANDATORY))
                .hasMessage("Offering is full.");
    }

    @Test
    void cancellingFreesTheSlotAndKeepsTheHistory() {
        Registration registration = new Registration();
        SubjectOffering offering = offering();
        enroll(registration, offering, EnrollmentType.ELECTIVE);

        Enrollment cancelled = registration.cancel(offering.getId(), CancellationReason.STUDENT_REQUEST, NOW);

        assertThat(cancelled.getStatus()).isEqualTo(EnrollmentStatus.CANCELLED);
        assertThat(cancelled.getCancellationReason()).isEqualTo(CancellationReason.STUDENT_REQUEST);
        assertThat(cancelled.getCancelledAt()).isEqualTo(NOW);
        assertThat(registration.countActive(EnrollmentType.ELECTIVE)).isZero();
        assertThat(registration.getEnrollments()).hasSize(1);

        // The student may take the subject again.
        enroll(registration, offering, EnrollmentType.ELECTIVE);
        assertThat(registration.activeEnrollments()).hasSize(1);

        assertThatThrownBy(() -> registration.cancel("other", CancellationReason.STUDENT_REQUEST, NOW))
                .hasMessage("Enrollment not found.");
    }

    @Test
    void confirmingNeedsAnActiveEnrollmentAndHappensOnce() {
        Registration registration = new Registration();

        assertThatThrownBy(() -> registration.confirm(NOW))
                .hasMessage("Registration has no active enrollments.");

        enroll(registration, offering(), EnrollmentType.MANDATORY);
        registration.confirm(NOW);

        assertThat(registration.isConfirmed()).isTrue();
        assertThat(registration.getConfirmedAt()).isEqualTo(NOW);
        assertThatThrownBy(() -> registration.confirm(NOW))
                .hasMessage("Registration already confirmed.");
    }

    @Test
    void totalsAndBillingCountOnlyActiveEnrollments() {
        Registration registration = new Registration();
        registration.setStudentId("student");
        registration.setSemesterId("semester");
        enroll(registration, offering(), EnrollmentType.MANDATORY);
        enroll(registration, offering(), EnrollmentType.ELECTIVE);
        SubjectOffering dropped = offering();
        enroll(registration, dropped, EnrollmentType.MANDATORY);
        registration.cancel(dropped.getId(), CancellationReason.OFFERING_CANCELLED, NOW);

        assertThat(registration.totalCredits()).isEqualTo(8);
        assertThat(registration.totalAmount()).isEqualByComparingTo("1000.00");

        BillingNotification notification = BillingNotification.from(
                registration, BillingNotificationType.ADJUSTMENT, NOW);

        assertThat(notification.getStudentId()).isEqualTo("student");
        assertThat(notification.getItems()).extracting(BillingItem::getSubjectCode).containsExactly("S1", "S2");
        assertThat(notification.getTotalAmount()).isEqualByComparingTo("1000.00");
        assertThat(notification.getSentAt()).isEqualTo(NOW);
    }
}
