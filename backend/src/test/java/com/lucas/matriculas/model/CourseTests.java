package com.lucas.matriculas.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CourseTests {

    @Test
    void addSubjectIgnoresDuplicates() {
        Course course = new Course();

        course.addSubject("s1");
        course.addSubject("s2");
        course.addSubject("s1");

        assertThat(course.getSubjectIds()).containsExactly("s1", "s2");
        assertThat(course.hasSubject("s2")).isTrue();
    }

    @Test
    void removeSubjectTakesItOut() {
        Course course = new Course();

        course.addSubject("s1");
        course.addSubject("s2");
        course.removeSubject("s1");
        course.removeSubject("missing");

        assertThat(course.getSubjectIds()).containsExactly("s2");
        assertThat(course.hasSubject("s1")).isFalse();
    }
}
