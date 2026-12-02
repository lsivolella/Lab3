package com.lucas.matriculas.enums;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class EnrollmentTypeTests {

    @Test
    void studentCanHaveFourMandatoryAndTwoElectiveSubjects() {
        assertThat(EnrollmentType.MANDATORY.getLimit()).isEqualTo(4);
        assertThat(EnrollmentType.ELECTIVE.getLimit()).isEqualTo(2);
    }
}
