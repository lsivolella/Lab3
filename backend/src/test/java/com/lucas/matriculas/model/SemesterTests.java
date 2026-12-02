package com.lucas.matriculas.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.lucas.matriculas.enums.SemesterStatus;

class SemesterTests {

    private static final LocalDate START = LocalDate.of(2027, 1, 10);
    private static final LocalDate END = LocalDate.of(2027, 1, 20);

    @Test
    void labelJoinsYearAndTerm() {
        Semester semester = new Semester();
        semester.setYear(2027);
        semester.setTerm(2);

        assertThat(semester.getLabel()).isEqualTo("2027/2");
    }

    @Test
    void curriculumIsEditableOnlyWhilePlanning() {
        Semester semester = new Semester();

        assertThat(semester.canEditCurriculum()).isTrue();

        semester.openEnrollment(START, END);

        assertThat(semester.canEditCurriculum()).isFalse();
    }

    @Test
    void periodIsOpenFromStartToEndInclusive() {
        Semester semester = new Semester();
        semester.openEnrollment(START, END);

        assertThat(semester.isEnrollmentOpen(START.minusDays(1))).isFalse();
        assertThat(semester.isEnrollmentOpen(START)).isTrue();
        assertThat(semester.isEnrollmentOpen(END)).isTrue();
        assertThat(semester.isEnrollmentOpen(END.plusDays(1))).isFalse();
    }

    @Test
    void openingNeedsPlanningAndEndAfterStart() {
        Semester semester = new Semester();

        assertThatThrownBy(() -> semester.openEnrollment(END, START))
                .isInstanceOf(IllegalArgumentException.class);

        semester.openEnrollment(START, END);

        assertThatThrownBy(() -> semester.openEnrollment(START, END))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void closingEndsThePeriodForGood() {
        Semester semester = new Semester();
        Instant now = Instant.parse("2027-01-21T12:00:00Z");

        assertThatThrownBy(() -> semester.close(now)).isInstanceOf(IllegalStateException.class);

        semester.openEnrollment(START, END);
        semester.close(now);

        assertThat(semester.getStatus()).isEqualTo(SemesterStatus.CLOSED);
        assertThat(semester.getClosedAt()).isEqualTo(now);
        assertThat(semester.isEnrollmentOpen(START)).isFalse();
    }
}
