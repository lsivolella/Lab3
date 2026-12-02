package com.lucas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.lucas.matriculas.dto.billing.BillingNotificationResponse;
import com.lucas.matriculas.dto.student.StudentRequest;
import com.lucas.matriculas.dto.student.StudentResponse;
import com.lucas.matriculas.service.BillingService;
import com.lucas.matriculas.service.StudentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;
    private final BillingService billingService;

    public StudentController(StudentService studentService, BillingService billingService) {
        this.studentService = studentService;
        this.billingService = billingService;
    }

    @GetMapping
    public List<StudentResponse> list() {
        return studentService.list();
    }

    @GetMapping("/{id}")
    public StudentResponse get(@PathVariable String id) {
        return studentService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentResponse create(@Valid @RequestBody StudentRequest request) {
        return studentService.create(request);
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable String id, @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        studentService.delete(id);
    }

    /** Notifications sent to the billing system for the student. */
    @GetMapping("/{id}/billing-notifications")
    public List<BillingNotificationResponse> billingNotifications(@PathVariable String id) {
        return billingService.listByStudent(id);
    }
}
