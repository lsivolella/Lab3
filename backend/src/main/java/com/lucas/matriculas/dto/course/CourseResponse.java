package com.lucas.matriculas.dto.course;

import java.util.List;

import com.lucas.matriculas.dto.subject.SubjectResponse;

public record CourseResponse(String id, String name, int credits, List<SubjectResponse> subjects) {
}
