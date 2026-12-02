package com.lucas.matriculas.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/** Semesters, curriculum (offerings) and the opening of the enrollment period. */
class SemesterIntegrationTests extends IntegrationTestSupport {

    // --------------------------------------------------------------- semesters

    @Test
    void semesterStartsInPlanningAndCannotRepeat() throws Exception {
        send(post("/api/semesters"), semesterJson(2027, 1))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.label").value("2027/1"))
                .andExpect(jsonPath("$.status").value("PLANNING"))
                .andExpect(jsonPath("$.enrollmentOpen").value(false));

        send(post("/api/semesters"), semesterJson(2027, 1))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.term").value("Semester already registered."));

        send(post("/api/semesters"), semesterJson(2027, 3))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.term").value("Term must be 1 or 2."));
    }

    @Test
    void semestersAreListedMostRecentFirst() throws Exception {
        createSemester(2026, 2);
        createSemester(2027, 2);
        createSemester(2027, 1);

        mockMvc.perform(get("/api/semesters"))
                .andExpect(jsonPath("$[0].label").value("2027/2"))
                .andExpect(jsonPath("$[1].label").value("2027/1"))
                .andExpect(jsonPath("$[2].label").value("2026/2"));
    }

    // -------------------------------------------------------------- curriculum

    @Test
    void offeringShowsSubjectProfessorAndSeats() throws Exception {
        String semester = createSemester(2027, 1);
        String subject = createSubject("LES101");
        String professor = createProfessor("professor@matriculas.edu");

        send(post("/api/semesters/" + semester + "/offerings"), offeringJson(subject, professor))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.semesterLabel").value("2027/1"))
                .andExpect(jsonPath("$.subjectCode").value("LES101"))
                .andExpect(jsonPath("$.professorName").value("Ana Ribeiro"))
                .andExpect(jsonPath("$.enrolledCount").value(0))
                .andExpect(jsonPath("$.remainingSeats").value(60))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void subjectIsOfferedOnceAndProfessorMustExist() throws Exception {
        String semester = createSemester(2027, 1);
        String subject = createSubject("LES101");
        String professor = createProfessor("professor@matriculas.edu");
        created(post("/api/semesters/" + semester + "/offerings"), offeringJson(subject, professor));

        send(post("/api/semesters/" + semester + "/offerings"), offeringJson(subject, professor))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.subjectId").value("Subject already offered in this semester."));

        // A student id is not a professor.
        String course = createCourse("Engenharia de Software");
        String student = createStudent("aluno@matriculas.edu", "2027000001", course);

        send(post("/api/semesters/" + semester + "/offerings"), offeringJson(createSubject("LES102"), student))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.professorId").value("Professor not found."));
    }

    @Test
    void offeringCanChangeProfessorAndBeRemovedWhilePlanning() throws Exception {
        String semester = createSemester(2027, 1);
        String subject = createSubject("LES101");
        String offering = created(post("/api/semesters/" + semester + "/offerings"),
                offeringJson(subject, createProfessor("ana@matriculas.edu")));
        String other = created(post("/api/professors"), professorJson("Carlos Lima", "carlos@matriculas.edu", "senha1234"));

        send(put("/api/semesters/" + semester + "/offerings/" + offering), offeringJson(subject, other))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.professorName").value("Carlos Lima"));

        mockMvc.perform(delete("/api/semesters/" + semester + "/offerings/" + offering).with(csrf()))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/semesters/" + semester + "/offerings"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    // ------------------------------------------------------- enrollment period

    @Test
    void periodNeedsOfferingsAndEndAfterStart() throws Exception {
        String semester = createSemester(2027, 1);

        send(post("/api/semesters/" + semester + "/enrollment-period/open"), periodJson("2027-01-10", "2027-01-20"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Curriculum has no offerings."));

        created(post("/api/semesters/" + semester + "/offerings"),
                offeringJson(createSubject("LES101"), createProfessor("professor@matriculas.edu")));

        send(post("/api/semesters/" + semester + "/enrollment-period/open"), periodJson("2027-01-20", "2027-01-20"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.enrollmentEnd").value("End date must be after start date."));
    }

    @Test
    void openPeriodLocksTheCurriculumAndAcceptsEnrollmentsToday() throws Exception {
        String semester = createSemester(2027, 1);
        String professor = createProfessor("professor@matriculas.edu");
        created(post("/api/semesters/" + semester + "/offerings"), offeringJson(createSubject("LES101"), professor));
        LocalDate today = LocalDate.now();

        send(post("/api/semesters/" + semester + "/enrollment-period/open"),
                periodJson(today.minusDays(1).toString(), today.plusDays(7).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ENROLLMENT_OPEN"))
                .andExpect(jsonPath("$.enrollmentOpen").value(true));

        send(post("/api/semesters/" + semester + "/offerings"), offeringJson(createSubject("LES102"), professor))
                .andExpect(status().isConflict());

        send(post("/api/semesters/" + semester + "/enrollment-period/open"),
                periodJson(today.toString(), today.plusDays(7).toString()))
                .andExpect(status().isConflict());
    }

    @Test
    void onlyOneSemesterHasItsPeriodOpen() throws Exception {
        String professor = createProfessor("professor@matriculas.edu");
        String subject = createSubject("LES101");
        String first = createSemester(2027, 1);
        String second = createSemester(2027, 2);
        created(post("/api/semesters/" + first + "/offerings"), offeringJson(subject, professor));
        created(post("/api/semesters/" + second + "/offerings"), offeringJson(subject, professor));

        send(post("/api/semesters/" + first + "/enrollment-period/open"), periodJson("2027-01-10", "2027-01-20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrollmentOpen").value(false));

        send(post("/api/semesters/" + second + "/enrollment-period/open"), periodJson("2027-07-10", "2027-07-20"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Another semester already has its enrollment period open."));
    }
}
