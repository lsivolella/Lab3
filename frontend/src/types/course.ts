// Mirrors the backend DTOs in com.lucas.matriculas.dto.course.

import type { SubjectResponse } from './subject';

export interface CourseResponse {
    id: string;
    name: string;
    credits: number;
    /** Subjects of the course, by code. */
    subjects: SubjectResponse[];
}

export interface CourseRequest {
    name: string;
    credits: number;
    subjectIds: string[];
}
