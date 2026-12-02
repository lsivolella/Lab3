package com.lucas.matriculas.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.lucas.matriculas.enums.OfferingStatus;

class SubjectOfferingTests {

    @Test
    void remainingSeatsCountDownFromSixty() {
        SubjectOffering offering = new SubjectOffering();

        assertThat(offering.remainingSeats()).isEqualTo(60);

        offering.setEnrolledCount(59);
        assertThat(offering.remainingSeats()).isEqualTo(1);

        offering.setEnrolledCount(60);
        assertThat(offering.remainingSeats()).isZero();
    }

    @Test
    void onlyOpenOfferingsAcceptEnrollments() {
        SubjectOffering offering = new SubjectOffering();

        assertThat(offering.isAcceptingEnrollments()).isTrue();

        offering.setStatus(OfferingStatus.FULL);
        assertThat(offering.isAcceptingEnrollments()).isFalse();
    }

    @Test
    void closingActivatesWithThreeStudentsAndCancelsWithFewer() {
        SubjectOffering three = new SubjectOffering();
        three.setEnrolledCount(3);
        SubjectOffering two = new SubjectOffering();
        two.setEnrolledCount(2);

        assertThat(three.resolveEnrollmentPeriod()).isEqualTo(OfferingStatus.ACTIVE);
        assertThat(two.resolveEnrollmentPeriod()).isEqualTo(OfferingStatus.CANCELLED);
        assertThat(two.getStatus()).isEqualTo(OfferingStatus.CANCELLED);
    }
}
