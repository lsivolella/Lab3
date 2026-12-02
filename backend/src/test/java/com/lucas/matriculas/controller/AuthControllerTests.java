package com.lucas.matriculas.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.lucas.matriculas.config.SecurityConfig;
import com.lucas.matriculas.enums.Role;
import com.lucas.matriculas.model.Professor;
import com.lucas.matriculas.model.Secretary;
import com.lucas.matriculas.model.Student;
import com.lucas.matriculas.model.User;
import com.lucas.matriculas.repository.UserRepository;
import com.lucas.matriculas.service.AppUserDetailsService;
import com.lucas.matriculas.service.UserService;

/**
 * Login, logout, current user and password change for the three profiles,
 * through the real security configuration. The user repository is mocked, so
 * these tests do not need MongoDB.
 */
@WebMvcTest(controllers = { AuthController.class, UserController.class })
@Import({ SecurityConfig.class, AppUserDetailsService.class, UserService.class })
class AuthControllerTests {

    private static final String PASSWORD = "senha1234";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UserRepository userRepository;

    private User secretary;
    private User professor;
    private User student;

    @BeforeEach
    void setUp() {
        secretary = account(new Secretary(), "s1", "secretaria@matriculas.edu", Role.SECRETARY);
        professor = account(new Professor(), "p1", "professor@matriculas.edu", Role.PROFESSOR);
        student = account(new Student(), "a1", "aluno@matriculas.edu", Role.STUDENT);

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        for (User user : new User[] { secretary, professor, student }) {
            when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "secretaria@matriculas.edu, SECRETARY",
            "professor@matriculas.edu, PROFESSOR",
            "aluno@matriculas.edu, STUDENT" })
    void everyProfileLogsInWithEmailAndPassword(String email, Role role) throws Exception {
        MockHttpSession session = login(email, PASSWORD);

        mockMvc.perform(get("/api/users/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value(role.name()));
    }

    @Test
    void loginIgnoresEmailCase() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson("Aluno@Matriculas.EDU", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("STUDENT"));
    }

    @Test
    void wrongPasswordIsRejectedWithGenericMessage() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson("aluno@matriculas.edu", "wrong-password")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password."));
    }

    @Test
    void unknownEmailIsRejectedWithSameMessage() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson("ninguem@matriculas.edu", PASSWORD)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Invalid email or password."));
    }

    @Test
    void deactivatedAccountCannotLogIn() throws Exception {
        student.deactivate(Instant.now());

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson("aluno@matriculas.edu", PASSWORD)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void blankFieldsReturnValidationErrors() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson("", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void apiRequiresLogin() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        MockHttpSession session = login("professor@matriculas.edu", PASSWORD);

        mockMvc.perform(post("/api/auth/logout").session(session).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/me").session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void eachAreaOfTheApiBelongsToOneRole() throws Exception {
        MockHttpSession studentSession = login("aluno@matriculas.edu", PASSWORD);
        MockHttpSession professorSession = login("professor@matriculas.edu", PASSWORD);
        MockHttpSession secretarySession = login("secretaria@matriculas.edu", PASSWORD);

        mockMvc.perform(get("/api/students").session(studentSession))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/semesters").session(professorSession))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/registrations/me").session(secretarySession))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/registrations/me").session(professorSession))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/classes").session(studentSession))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/offerings/o1/students").session(studentSession))
                .andExpect(status().isForbidden());
    }

    @Test
    void changePasswordChecksTheCurrentOne() throws Exception {
        MockHttpSession session = login("aluno@matriculas.edu", PASSWORD);

        mockMvc.perform(put("/api/users/me/password").session(session).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"wrong-password\",\"newPassword\":\"nova-senha-123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Current password is incorrect."));

        verify(userRepository, never()).save(any());

        mockMvc.perform(put("/api/users/me/password").session(session).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"" + PASSWORD + "\",\"newPassword\":\"nova-senha-123\"}"))
                .andExpect(status().isNoContent());

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertThat(passwordEncoder.matches("nova-senha-123", saved.getValue().getPasswordHash())).isTrue();
    }

    @Test
    void changePasswordRequiresCsrfToken() throws Exception {
        MockHttpSession session = login("aluno@matriculas.edu", PASSWORD);

        mockMvc.perform(put("/api/users/me/password").session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"currentPassword\":\"" + PASSWORD + "\",\"newPassword\":\"nova-senha-123\"}"))
                .andExpect(status().isForbidden());
    }

    private MockHttpSession login(String email, String password) throws Exception {
        return (MockHttpSession) mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson(email, password)))
                .andExpect(status().isOk())
                .andReturn()
                .getRequest()
                .getSession(false);
    }

    private static String loginJson(String email, String password) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}";
    }

    private User account(User user, String id, String email, Role role) {
        user.setId(id);
        user.setName(role.name());
        user.setEmail(email);
        user.setRole(role);
        user.setPasswordHash(passwordEncoder.encode(PASSWORD));
        return user;
    }
}
