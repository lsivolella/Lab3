package com.lucas.matriculas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.lucas.matriculas.enums.OfferingStatus;
import com.lucas.matriculas.enums.SemesterStatus;
import com.lucas.matriculas.model.Semester;
import com.lucas.matriculas.model.Subject;
import com.lucas.matriculas.model.SubjectOffering;

/** Student enrollment (US11–US15), billing (US17) and the closing of the period (US09). */
class RegistrationIntegrationTests extends IntegrationTestSupport {

    private static final String ANA = "ana@matriculas.edu";
    private static final String BRUNO = "bruno@matriculas.edu";
    private static final String CARLA = "carla@matriculas.edu";
    private static final String DIEGO = "diego@matriculas.edu";

    private String course;
    private String professor;
    private int students;

    @BeforeEach
    void records() throws Exception {
        course = createCourse("Engenharia de Software");
        professor = createProfessor("professor@matriculas.edu");
        students = 0;
    }

    // --------------------------------------------------------------- helpers

    private String student(String email) throws Exception {
        students++;
        return createStudent(email, "202700000" + students, course);
    }

    /** A semester with the period open from today, offering the given subjects. */
    private String openSemester(String... subjectCodes) throws Exception {
        String semester = createSemester(2027, 1);

        for (String code : subjectCodes) {
            created(post("/api/semesters/" + semester + "/offerings"),
                    offeringJson(createSubject(code), professor));
        }

        LocalDate today = LocalDate.now();
        send(post("/api/semesters/" + semester + "/enrollment-period/open"),
                periodJson(today.toString(), today.plusDays(14).toString()))
                .andExpect(status().isOk());

        return semester;
    }

    private String offeringOf(String semester, String code) {
        return offeringRepository.findBySemesterId(semester).stream()
                .filter(offering -> offeringCode(offering).equals(code))
                .findFirst()
                .orElseThrow()
                .getId();
    }

    private String offeringCode(SubjectOffering offering) {
        return mongoTemplate.findById(offering.getSubjectId(), Subject.class).getCode();
    }

    private static MockHttpServletRequestBuilder as(String email, MockHttpServletRequestBuilder request) {
        return request.with(user(email).roles("STUDENT"));
    }

    private ResultActions enroll(String email, String offeringId, String type) throws Exception {
        return send(as(email, post("/api/registrations/me/enrollments")),
                """
                {"offeringId":"%s","type":"%s"}""".formatted(offeringId, type));
    }

    private ResultActions cancel(String email, String offeringId) throws Exception {
        return mockMvc.perform(as(email, delete("/api/registrations/me/enrollments/" + offeringId)).with(csrf()));
    }

    private ResultActions confirm(String email) throws Exception {
        return mockMvc.perform(as(email, post("/api/registrations/me/confirm")).with(csrf()));
    }

    private ResultActions me(String email) throws Exception {
        return mockMvc.perform(as(email, get("/api/registrations/me")));
    }

    private SubjectOffering offering(String id) {
        return offeringRepository.findById(id).orElseThrow();
    }

    // ------------------------------------------------------------------ tests

    @Test
    void withoutAnOpenedPeriodThereIsNoRegistration() throws Exception {
        student(ANA);
        createSemester(2027, 1);

        me(ANA)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No enrollment period has been opened yet."));
    }

    @Test
    void studentSeesTheOfferingsAndAnEmptyRegistration() throws Exception {
        student(ANA);
        openSemester("LES101", "BD201");

        mockMvc.perform(as(ANA, get("/api/registrations/offerings")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].subjectCode").value("BD201"))
                .andExpect(jsonPath("$[0].price").value(500))
                .andExpect(jsonPath("$[0].remainingSeats").value(60));

        me(ANA)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").doesNotExist())
                .andExpect(jsonPath("$.semester.label").value("2027/1"))
                .andExpect(jsonPath("$.semester.enrollmentOpen").value(true))
                .andExpect(jsonPath("$.enrollments.length()").value(0))
                .andExpect(jsonPath("$.mandatoryLimit").value(4))
                .andExpect(jsonPath("$.electiveLimit").value(2))
                .andExpect(jsonPath("$.totalAmount").value(0));
    }

    @Test
    void enrollingTakesASeatAndUpdatesTheTotals() throws Exception {
        student(ANA);
        String semester = openSemester("LES101", "BD201");
        String les = offeringOf(semester, "LES101");
        String bd = offeringOf(semester, "BD201");

        enroll(ANA, les, "MANDATORY").andExpect(status().isOk());
        enroll(ANA, bd, "ELECTIVE")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrollments.length()").value(2))
                .andExpect(jsonPath("$.enrollments[0].subjectCode").value("BD201"))
                .andExpect(jsonPath("$.enrollments[0].professorName").value("Ana Ribeiro"))
                .andExpect(jsonPath("$.enrollments[0].type").value("ELECTIVE"))
                .andExpect(jsonPath("$.enrollments[0].offeringStatus").value("OPEN"))
                .andExpect(jsonPath("$.mandatoryCount").value(1))
                .andExpect(jsonPath("$.electiveCount").value(1))
                .andExpect(jsonPath("$.totalCredits").value(8))
                .andExpect(jsonPath("$.totalAmount").value(1000))
                .andExpect(jsonPath("$.confirmedAt").doesNotExist());

        assertThat(offering(les).getEnrolledCount()).isEqualTo(1);
    }

    @Test
    void enrollmentRulesAreChecked() throws Exception {
        student(ANA);
        String semester = openSemester("A1", "A2", "A3");
        String a1 = offeringOf(semester, "A1");

        enroll(ANA, a1, "MANDATORY").andExpect(status().isOk());
        enroll(ANA, a1, "ELECTIVE")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Already enrolled in this subject."));

        enroll(ANA, offeringOf(semester, "A2"), "ELECTIVE").andExpect(status().isOk());
        enroll(ANA, offeringOf(semester, "A3"), "ELECTIVE").andExpect(status().isOk());
        // Only the accepted enrollments took seats.
        assertThat(offering(a1).getEnrolledCount()).isEqualTo(1);

        String other = createSemester(2027, 2);
        String foreign = offering(other, createSubject("X1"), professor);
        enroll(ANA, foreign, "MANDATORY")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Offering not found."));

        send(as(ANA, post("/api/registrations/me/enrollments")), "{\"offeringId\":\"" + a1 + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.type").value("Enrollment type is required."));
    }

    @Test
    void electiveLimitIsTwo() throws Exception {
        student(ANA);
        String semester = openSemester("A1", "A2", "A3");

        enroll(ANA, offeringOf(semester, "A1"), "ELECTIVE").andExpect(status().isOk());
        enroll(ANA, offeringOf(semester, "A2"), "ELECTIVE").andExpect(status().isOk());
        enroll(ANA, offeringOf(semester, "A3"), "ELECTIVE")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Elective enrollment limit reached."));
    }

    @Test
    void sixtiethStudentFillsTheOfferingAndACancellationReopensIt() throws Exception {
        student(ANA);
        student(BRUNO);
        String semester = openSemester("LES101");
        String les = offeringOf(semester, "LES101");
        SubjectOffering almostFull = offering(les);
        almostFull.setEnrolledCount(59);
        offeringRepository.save(almostFull);

        enroll(ANA, les, "MANDATORY").andExpect(status().isOk());
        assertThat(offering(les).getStatus()).isEqualTo(OfferingStatus.FULL);
        assertThat(offering(les).getEnrolledCount()).isEqualTo(60);

        enroll(BRUNO, les, "MANDATORY")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Offering is full."));

        cancel(ANA, les)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enrollments[0].status").value("CANCELLED"))
                .andExpect(jsonPath("$.enrollments[0].cancellationReason").value("STUDENT_REQUEST"))
                .andExpect(jsonPath("$.mandatoryCount").value(0));
        assertThat(offering(les).getStatus()).isEqualTo(OfferingStatus.OPEN);
        assertThat(offering(les).getEnrolledCount()).isEqualTo(59);

        enroll(BRUNO, les, "MANDATORY").andExpect(status().isOk());
        cancel(ANA, les)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Enrollment not found."));
    }

    @Test
    void confirmationAndLaterChangesAreBilled() throws Exception {
        String ana = student(ANA);
        String semester = openSemester("LES101", "BD201");

        confirm(ANA)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Registration has no active enrollments."));

        enroll(ANA, offeringOf(semester, "LES101"), "MANDATORY");
        confirm(ANA)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.confirmedAt").exists())
                .andExpect(jsonPath("$.lastBilledAt").exists());
        confirm(ANA)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Registration already confirmed."));

        enroll(ANA, offeringOf(semester, "BD201"), "ELECTIVE").andExpect(status().isOk());

        // Secretary view of the notifications, the most recent first.
        mockMvc.perform(get("/api/students/" + ana + "/billing-notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("UPDATE"))
                .andExpect(jsonPath("$[0].items.length()").value(2))
                .andExpect(jsonPath("$[0].totalAmount").value(1000))
                .andExpect(jsonPath("$[1].type").value("CONFIRMATION"))
                .andExpect(jsonPath("$[1].items[0].subjectCode").value("LES101"));
    }

    @Test
    void changesOutsideThePeriodDatesAreRefused() throws Exception {
        student(ANA);
        Semester semester = new Semester();
        semester.setYear(2027);
        semester.setTerm(1);
        semester.setStatus(SemesterStatus.ENROLLMENT_OPEN);
        semester.setEnrollmentStart(LocalDate.now().plusDays(1));
        semester.setEnrollmentEnd(LocalDate.now().plusDays(10));
        String semesterId = semesterRepository.save(semester).getId();
        String les = offering(semesterId, createSubject("LES101"), professor);

        me(ANA)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.semester.enrollmentOpen").value(false));
        enroll(ANA, les, "MANDATORY")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Enrollment period is not open."));
    }

    @Test
    void onlyStudentsUseTheRegistrationApi() throws Exception {
        openSemester("LES101");

        // The class default user is the secretary.
        mockMvc.perform(get("/api/registrations/me")).andExpect(status().isForbidden());
        mockMvc.perform(as(ANA, get("/api/semesters"))).andExpect(status().isForbidden());
    }

    @Test
    void closingResolvesOfferingsConfirmsAndBillsAffectedStudents() throws Exception {
        String ana = student(ANA);
        String bruno = student(BRUNO);
        String carla = student(CARLA);
        student(DIEGO);
        String semester = openSemester("LES101", "BD201");
        String les = offeringOf(semester, "LES101");
        String bd = offeringOf(semester, "BD201");

        // LES101 reaches 3 students; BD201 has only Ana's and Carla's.
        enroll(ANA, les, "MANDATORY");
        enroll(BRUNO, les, "MANDATORY");
        enroll(DIEGO, les, "MANDATORY");
        enroll(ANA, bd, "ELECTIVE");
        enroll(CARLA, bd, "MANDATORY");
        confirm(ANA).andExpect(status().isOk());
        cancel(DIEGO, les);
        enroll(DIEGO, les, "ELECTIVE");

        send(post("/api/semesters/" + semester + "/enrollment-period/close"), "")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED"))
                .andExpect(jsonPath("$.closedAt").exists());

        assertThat(offering(les).getStatus()).isEqualTo(OfferingStatus.ACTIVE);
        assertThat(offering(bd).getStatus()).isEqualTo(OfferingStatus.CANCELLED);

        // Ana (confirmed) loses BD201: adjustment with LES101 only.
        me(ANA)
                .andExpect(jsonPath("$.semester.status").value("CLOSED"))
                .andExpect(jsonPath("$.enrollments[0].subjectCode").value("LES101"))
                .andExpect(jsonPath("$.enrollments[0].offeringStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.enrollments[1].subjectCode").value("BD201"))
                .andExpect(jsonPath("$.enrollments[1].status").value("CANCELLED"))
                .andExpect(jsonPath("$.enrollments[1].cancellationReason").value("OFFERING_CANCELLED"))
                .andExpect(jsonPath("$.totalAmount").value(500));
        mockMvc.perform(get("/api/students/" + ana + "/billing-notifications"))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("ADJUSTMENT"))
                .andExpect(jsonPath("$[0].items.length()").value(1));

        // Bruno did not confirm: confirmed now and billed for the first time.
        me(BRUNO).andExpect(jsonPath("$.confirmedAt").exists());
        mockMvc.perform(get("/api/students/" + bruno + "/billing-notifications"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("CONFIRMATION"));

        // Carla lost her only subject before confirming: nothing to bill.
        me(CARLA)
                .andExpect(jsonPath("$.confirmedAt").doesNotExist())
                .andExpect(jsonPath("$.enrollments[0].status").value("CANCELLED"));
        mockMvc.perform(get("/api/students/" + carla + "/billing-notifications"))
                .andExpect(jsonPath("$.length()").value(0));

        // The semester is over for everyone.
        enroll(BRUNO, bd, "ELECTIVE")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Enrollment period is not open."));
        send(post("/api/semesters/" + semester + "/enrollment-period/close"), "")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Enrollment period is not open."));
    }
}
