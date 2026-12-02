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

import com.lucas.matriculas.dto.professor.ProfessorRequest;
import com.lucas.matriculas.dto.professor.ProfessorResponse;
import com.lucas.matriculas.service.ProfessorService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/professors")
public class ProfessorController {

    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @GetMapping
    public List<ProfessorResponse> list() {
        return professorService.list();
    }

    @GetMapping("/{id}")
    public ProfessorResponse get(@PathVariable String id) {
        return professorService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfessorResponse create(@Valid @RequestBody ProfessorRequest request) {
        return professorService.create(request);
    }

    @PutMapping("/{id}")
    public ProfessorResponse update(@PathVariable String id, @Valid @RequestBody ProfessorRequest request) {
        return professorService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        professorService.delete(id);
    }
}
