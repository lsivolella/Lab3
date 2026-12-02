package com.lucas.matriculas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;
import com.lucas.matriculas.enums.SemesterStatus;
import com.lucas.matriculas.model.Registration;
import com.lucas.matriculas.model.Semester;
import com.lucas.matriculas.model.SubjectOffering;
import com.lucas.matriculas.repository.RegistrationRepository;
import com.lucas.matriculas.repository.SemesterRepository;
import com.lucas.matriculas.repository.SubjectOfferingRepository;

/**
 * Base of the API tests against a real MongoDB: the Atlas cluster of
 * backend/.env, in the separate database "matriculas-test", emptied before
 * each test. Seeds are off, and the requests run as a secretary
 * (@WithMockUser) unless a test says otherwise.
 */
@SpringBootTest(properties = {
        "spring.mongodb.database=" + IntegrationTestSupport.DATABASE,
        "app.seed.secretary.password=",
        "app.seed.demo.enabled=false" })
@AutoConfigureMockMvc
@WithMockUser(username = "secretaria@matriculas.edu", roles = "SECRETARY")
abstract class IntegrationTestSupport {

    static final String DATABASE = "matriculas-test";

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected MongoTemplate mongoTemplate;

    @Autowired
    protected SemesterRepository semesterRepository;

    @Autowired
    protected SubjectOfferingRepository offeringRepository;

    @Autowired
    protected RegistrationRepository registrationRepository;

    @BeforeEach
    void emptyTestDatabase() {
        // Never clean the real database by mistake.
        assertThat(mongoTemplate.getDb().getName()).isEqualTo(DATABASE);

        // Removes the documents but keeps the collections and their indexes.
        mongoTemplate.getCollectionNames()
                .forEach(collection -> mongoTemplate.remove(new Query(), collection));
    }

    // ------------------------------------------------------------- requests

    protected ResultActions send(MockHttpServletRequestBuilder request, String json) throws Exception {
        return mockMvc.perform(request.with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    /** Sends the request, expects 201 Created and returns the new id. */
    protected String created(MockHttpServletRequestBuilder request, String json) throws Exception {
        String body = send(request, json)
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    protected String createSubject(String code) throws Exception {
        return created(post("/api/subjects"), subjectJson(code, "Disciplina " + code, 4, "500"));
    }

    protected String createCourse(String name, String... subjectIds) throws Exception {
        return created(post("/api/courses"), courseJson(name, subjectIds));
    }

    protected String createProfessor(String email) throws Exception {
        return created(post("/api/professors"), professorJson("Ana Ribeiro", email, "senha1234"));
    }

    protected String createStudent(String email, String registrationNumber, String courseId) throws Exception {
        return created(post("/api/students"), studentJson(email, registrationNumber, courseId, "senha1234"));
    }

    protected String createSemester(int year, int term) throws Exception {
        return created(post("/api/semesters"), semesterJson(year, term));
    }

    // ------------------------------------------------------ direct documents

    /** A semester saved directly, in any status (the API only moves forward). */
    protected String semester(SemesterStatus status) {
        Semester semester = new Semester();
        semester.setYear(2020 + (int) semesterRepository.count());
        semester.setTerm(1);
        semester.setStatus(status);
        return semesterRepository.save(semester).getId();
    }

    protected String offering(String semesterId, String subjectId, String professorId) {
        SubjectOffering offering = new SubjectOffering();
        offering.setSemesterId(semesterId);
        offering.setSubjectId(subjectId);
        offering.setProfessorId(professorId);
        return offeringRepository.save(offering).getId();
    }

    protected void registration(String studentId, String semesterId) {
        Registration registration = new Registration();
        registration.setStudentId(studentId);
        registration.setSemesterId(semesterId);
        registrationRepository.save(registration);
    }

    // ------------------------------------------------------------------ JSON

    protected static String subjectJson(String code, String name, int credits, String price) {
        return """
                {"code":"%s","name":"%s","credits":%d,"price":%s}""".formatted(code, name, credits, price);
    }

    protected static String courseJson(String name, String... subjectIds) {
        String ids = String.join("\",\"", subjectIds);
        return """
                {"name":"%s","credits":200,"subjectIds":[%s]}"""
                .formatted(name, subjectIds.length == 0 ? "" : "\"" + ids + "\"");
    }

    protected static String professorJson(String name, String email, String password) {
        return """
                {"name":"%s","email":"%s","password":%s}""".formatted(name, email, quoted(password));
    }

    protected static String studentJson(String email, String registrationNumber, String courseId, String password) {
        return """
                {"name":"Bruno Almeida","email":"%s","registrationNumber":"%s","courseId":"%s","password":%s}"""
                .formatted(email, registrationNumber, courseId, quoted(password));
    }

    protected static String semesterJson(int year, int term) {
        return """
                {"year":%d,"term":%d}""".formatted(year, term);
    }

    protected static String offeringJson(String subjectId, String professorId) {
        return """
                {"subjectId":"%s","professorId":"%s"}""".formatted(subjectId, professorId);
    }

    protected static String periodJson(String start, String end) {
        return """
                {"enrollmentStart":"%s","enrollmentEnd":"%s"}""".formatted(start, end);
    }

    private static String quoted(String value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}
