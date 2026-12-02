package com.lucas.matriculas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.lucas.matriculas.enums.SemesterStatus;
import com.lucas.matriculas.model.User;
import com.lucas.matriculas.repository.CourseRepository;
import com.lucas.matriculas.repository.UserRepository;

/** Secretary records (courses, subjects, professors and students) through the API. */
class RecordsIntegrationTests extends IntegrationTestSupport {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    // ---------------------------------------------------------------- subjects

    @Test
    void subjectCodeIsStoredInUpperCaseAndCannotRepeat() throws Exception {
        send(post("/api/subjects"), subjectJson(" les101 ", "Laboratório", 4, "450.5"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("LES101"))
                .andExpect(jsonPath("$.price").value(450.50));

        send(post("/api/subjects"), subjectJson("LES101", "Outra", 2, "100"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.code").value("Subject code already registered."));
    }

    @Test
    void subjectCanBeUpdatedKeepingItsOwnCode() throws Exception {
        String id = createSubject("LES101");

        send(put("/api/subjects/" + id), subjectJson("LES101", "Laboratório II", 2, "300"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Laboratório II"))
                .andExpect(jsonPath("$.credits").value(2));
    }

    @Test
    void offeredSubjectCannotBeDeleted() throws Exception {
        String id = createSubject("LES101");
        offering(semester(SemesterStatus.PLANNING), id, null);

        mockMvc.perform(delete("/api/subjects/" + id).with(csrf()))
                .andExpect(status().isConflict());
    }

    @Test
    void deletedSubjectLeavesTheCourses() throws Exception {
        String keep = createSubject("LES101");
        String remove = createSubject("LES102");
        String course = createCourse("Engenharia de Software", keep, remove);

        mockMvc.perform(delete("/api/subjects/" + remove).with(csrf()))
                .andExpect(status().isNoContent());

        assertThat(courseRepository.findById(course).orElseThrow().getSubjectIds()).containsExactly(keep);
    }

    // ----------------------------------------------------------------- courses

    @Test
    void courseListsItsSubjectsByCode() throws Exception {
        String second = createSubject("LES102");
        String first = createSubject("LES101");
        String course = createCourse("Engenharia de Software", second, first, second);

        mockMvc.perform(get("/api/courses/" + course))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.subjects.length()").value(2))
                .andExpect(jsonPath("$.subjects[0].code").value("LES101"))
                .andExpect(jsonPath("$.subjects[1].code").value("LES102"));
    }

    @Test
    void courseNameCannotRepeatAndSubjectsMustExist() throws Exception {
        createCourse("Engenharia de Software");

        send(post("/api/courses"), courseJson("Engenharia de Software"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.name").exists());

        send(post("/api/courses"), courseJson("Ciência da Computação", "665f1f77bcf86cd799439011"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.subjectIds").value("Subject not found."));
    }

    @Test
    void courseWithStudentsCannotBeDeleted() throws Exception {
        String course = createCourse("Engenharia de Software");
        createStudent("aluno@matriculas.edu", "2027000001", course);

        mockMvc.perform(delete("/api/courses/" + course).with(csrf()))
                .andExpect(status().isConflict());

        String empty = createCourse("Ciência da Computação");

        mockMvc.perform(delete("/api/courses/" + empty).with(csrf()))
                .andExpect(status().isNoContent());
    }

    // -------------------------------------------------------------- professors

    @Test
    void professorAndStudentListsDoNotMix() throws Exception {
        String course = createCourse("Engenharia de Software");
        String professor = createProfessor("professor@matriculas.edu");
        String student = createStudent("aluno@matriculas.edu", "2027000001", course);

        mockMvc.perform(get("/api/professors"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("professor@matriculas.edu"));
        mockMvc.perform(get("/api/students"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].email").value("aluno@matriculas.edu"))
                .andExpect(jsonPath("$[0].courseName").value("Engenharia de Software"));

        mockMvc.perform(get("/api/professors/" + student)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/students/" + professor)).andExpect(status().isNotFound());
    }

    @Test
    void professorNeedsPasswordAndUniqueEmail() throws Exception {
        String course = createCourse("Engenharia de Software");
        createStudent("aluno@matriculas.edu", "2027000001", course);

        send(post("/api/professors"), professorJson("Ana", "ana@matriculas.edu", null))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.password").value("Password is required."));

        // The email of a student is taken too: all accounts share the login.
        send(post("/api/professors"), professorJson("Ana", "Aluno@Matriculas.EDU", "senha1234"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.email").value("Email already registered."));
    }

    @Test
    void blankPasswordOnUpdateKeepsTheCurrentOne() throws Exception {
        String id = createProfessor("professor@matriculas.edu");

        send(put("/api/professors/" + id), professorJson("Ana Ribeiro Souza", "professor@matriculas.edu", null))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana Ribeiro Souza"));

        User saved = userRepository.findById(id).orElseThrow();
        assertThat(passwordEncoder.matches("senha1234", saved.getPasswordHash())).isTrue();
    }

    @Test
    void professorOfSemesterInProgressCannotBeDeleted() throws Exception {
        String professor = createProfessor("professor@matriculas.edu");
        offering(semester(SemesterStatus.ENROLLMENT_OPEN), createSubject("LES101"), professor);

        mockMvc.perform(delete("/api/professors/" + professor).with(csrf()))
                .andExpect(status().isConflict());
    }

    @Test
    void professorWhoTaughtOnlyClosedSemestersIsDeactivated() throws Exception {
        String professor = createProfessor("professor@matriculas.edu");
        offering(semester(SemesterStatus.CLOSED), createSubject("LES101"), professor);

        mockMvc.perform(delete("/api/professors/" + professor).with(csrf()))
                .andExpect(status().isNoContent());

        assertThat(userRepository.findById(professor).orElseThrow().isActive()).isFalse();
        mockMvc.perform(get("/api/professors")).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void professorWithoutOfferingsIsRemoved() throws Exception {
        String professor = createProfessor("professor@matriculas.edu");

        mockMvc.perform(delete("/api/professors/" + professor).with(csrf()))
                .andExpect(status().isNoContent());

        assertThat(userRepository.findById(professor)).isEmpty();
    }

    // ---------------------------------------------------------------- students

    @Test
    void studentRegistrationNumberIsUniqueAndCourseMustExist() throws Exception {
        String course = createCourse("Engenharia de Software");
        createStudent("aluno@matriculas.edu", "2027000001", course);

        send(post("/api/students"), studentJson("outro@matriculas.edu", "2027000001", course, "senha1234"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.errors.registrationNumber").exists());

        send(post("/api/students"), studentJson("outro@matriculas.edu", "2027000002",
                "665f1f77bcf86cd799439011", "senha1234"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.courseId").value("Course not found."));
    }

    @Test
    void studentWithPastRegistrationsIsDeactivatedAndStaysListed() throws Exception {
        String course = createCourse("Engenharia de Software");
        String student = createStudent("aluno@matriculas.edu", "2027000001", course);
        registration(student, semester(SemesterStatus.CLOSED));

        mockMvc.perform(delete("/api/students/" + student).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/students"))
                .andExpect(jsonPath("$[0].id").value(student))
                .andExpect(jsonPath("$[0].active").value(false));

        send(put("/api/students/" + student), studentJson("aluno@matriculas.edu", "2027000001", course, null))
                .andExpect(status().isConflict());
    }

    @Test
    void studentRegisteredInSemesterInProgressCannotBeDeleted() throws Exception {
        String course = createCourse("Engenharia de Software");
        String student = createStudent("aluno@matriculas.edu", "2027000001", course);
        registration(student, semester(SemesterStatus.ENROLLMENT_OPEN));

        mockMvc.perform(delete("/api/students/" + student).with(csrf()))
                .andExpect(status().isConflict());
    }

    @Test
    void studentWithoutRegistrationsIsRemoved() throws Exception {
        String course = createCourse("Engenharia de Software");
        String student = createStudent("aluno@matriculas.edu", "2027000001", course);

        mockMvc.perform(delete("/api/students/" + student).with(csrf()))
                .andExpect(status().isNoContent());

        assertThat(userRepository.findById(student)).isEmpty();
    }
}
