package com.lucas.matriculas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;
import com.lucas.matriculas.enums.SemesterStatus;
import com.lucas.matriculas.model.Registration;
import com.lucas.matriculas.model.Semester;
import com.lucas.matriculas.model.SubjectOffering;
import com.lucas.matriculas.model.User;
import com.lucas.matriculas.repository.CourseRepository;
import com.lucas.matriculas.repository.RegistrationRepository;
import com.lucas.matriculas.repository.SemesterRepository;
import com.lucas.matriculas.repository.SubjectOfferingRepository;
import com.lucas.matriculas.repository.UserRepository;

/**
 * Secretary records (courses, subjects, professors and students) through the
 * API, against a real MongoDB: the Atlas cluster of backend/.env, in the
 * separate database "matriculas-test", emptied before each test. Seeds are
 * off, and the requests run as a secretary (@WithMockUser).
 */
@SpringBootTest(properties = {
        "spring.mongodb.database=" + RecordsIntegrationTests.DATABASE,
        "app.seed.secretary.password=",
        "app.seed.demo.enabled=false" })
@AutoConfigureMockMvc
@WithMockUser(username = "secretaria@matriculas.edu", roles = "SECRETARY")
class RecordsIntegrationTests {

    static final String DATABASE = "matriculas-test";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private SemesterRepository semesterRepository;

    @Autowired
    private SubjectOfferingRepository offeringRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    @BeforeEach
    void emptyTestDatabase() {
        // Never clean the real database by mistake.
        assertThat(mongoTemplate.getDb().getName()).isEqualTo(DATABASE);

        // Removes the documents but keeps the collections and their indexes.
        mongoTemplate.getCollectionNames()
                .forEach(collection -> mongoTemplate.remove(new Query(), collection));
    }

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

    // ----------------------------------------------------------------- helpers

    private ResultActions send(
            MockHttpServletRequestBuilder request,
            String json) throws Exception {
        return mockMvc.perform(request.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private String created(MockHttpServletRequestBuilder request,
            String json) throws Exception {
        String body = send(request, json)
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    private String createSubject(String code) throws Exception {
        return created(post("/api/subjects"), subjectJson(code, "Disciplina " + code, 4, "500"));
    }

    private String createCourse(String name, String... subjectIds) throws Exception {
        return created(post("/api/courses"), courseJson(name, subjectIds));
    }

    private String createProfessor(String email) throws Exception {
        return created(post("/api/professors"), professorJson("Ana Ribeiro", email, "senha1234"));
    }

    private String createStudent(String email, String registrationNumber, String courseId) throws Exception {
        return created(post("/api/students"), studentJson(email, registrationNumber, courseId, "senha1234"));
    }

    private String semester(SemesterStatus status) {
        Semester semester = new Semester();
        semester.setYear(2020 + (int) semesterRepository.count());
        semester.setTerm(1);
        semester.setStatus(status);
        return semesterRepository.save(semester).getId();
    }

    private void offering(String semesterId, String subjectId, String professorId) {
        SubjectOffering offering = new SubjectOffering();
        offering.setSemesterId(semesterId);
        offering.setSubjectId(subjectId);
        offering.setProfessorId(professorId);
        offeringRepository.save(offering);
    }

    private void registration(String studentId, String semesterId) {
        Registration registration = new Registration();
        registration.setStudentId(studentId);
        registration.setSemesterId(semesterId);
        registrationRepository.save(registration);
    }

    private static String subjectJson(String code, String name, int credits, String price) {
        return """
                {"code":"%s","name":"%s","credits":%d,"price":%s}""".formatted(code, name, credits, price);
    }

    private static String courseJson(String name, String... subjectIds) {
        String ids = String.join("\",\"", subjectIds);
        return """
                {"name":"%s","credits":200,"subjectIds":[%s]}"""
                .formatted(name, subjectIds.length == 0 ? "" : "\"" + ids + "\"");
    }

    private static String professorJson(String name, String email, String password) {
        return """
                {"name":"%s","email":"%s","password":%s}""".formatted(name, email, quoted(password));
    }

    private static String studentJson(String email, String registrationNumber, String courseId, String password) {
        return """
                {"name":"Bruno Almeida","email":"%s","registrationNumber":"%s","courseId":"%s","password":%s}"""
                .formatted(email, registrationNumber, courseId, quoted(password));
    }

    private static String quoted(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}
