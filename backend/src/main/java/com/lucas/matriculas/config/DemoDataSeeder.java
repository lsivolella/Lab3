package com.lucas.matriculas.config;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.lucas.matriculas.enums.Role;
import com.lucas.matriculas.model.Course;
import com.lucas.matriculas.model.Professor;
import com.lucas.matriculas.model.Student;
import com.lucas.matriculas.model.User;
import com.lucas.matriculas.repository.CourseRepository;
import com.lucas.matriculas.repository.UserRepository;

/**
 * Demo data to try the system, enabled by app.seed.demo.enabled. Creates (only
 * when missing) a course, a professor and a student, so every profile can log
 * in right after the first startup. All demo accounts share the password in
 * app.seed.demo.password.
 */
@Component
@Order(2)
public class DemoDataSeeder implements ApplicationRunner {

    static final String COURSE_NAME = "Engenharia de Software";
    static final String PROFESSOR_EMAIL = "professor@matriculas.edu";
    static final String STUDENT_EMAIL = "aluno@matriculas.edu";

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final SeedProperties properties;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(
            SeedProperties properties,
            UserRepository userRepository,
            CourseRepository courseRepository,
            PasswordEncoder passwordEncoder) {
        this.properties = properties;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.demo().enabled()) {
            return;
        }

        String password = properties.demo().password();

        if (password == null || password.isBlank()) {
            log.warn("Skipping demo data: app.seed.demo.password not configured.");
            return;
        }

        Course course = courseRepository.findByName(COURSE_NAME)
                .orElseGet(this::createCourse);

        if (!userRepository.existsByEmail(PROFESSOR_EMAIL)) {
            Professor professor = new Professor();

            fillAccount(professor, "Ana Ribeiro", PROFESSOR_EMAIL, Role.PROFESSOR, password);
            userRepository.save(professor);
            log.info("Demo professor created: {}.", PROFESSOR_EMAIL);
        }

        if (!userRepository.existsByEmail(STUDENT_EMAIL)) {
            Student student = new Student();

            fillAccount(student, "Bruno Almeida", STUDENT_EMAIL, Role.STUDENT, password);
            student.setRegistrationNumber("2027000001");
            student.setCourseId(course.getId());
            userRepository.save(student);
            log.info("Demo student created: {}.", STUDENT_EMAIL);
        }
    }

    private Course createCourse() {
        Course course = new Course();

        course.setName(COURSE_NAME);
        course.setCredits(200);

        log.info("Demo course created: {}.", COURSE_NAME);

        return courseRepository.save(course);
    }

    private void fillAccount(User user, String name, String email, Role role, String password) {
        Instant now = Instant.now();

        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(role);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
    }
}
