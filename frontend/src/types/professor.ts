// Mirrors the backend DTOs in com.lucas.matriculas.dto.professor.

export interface ProfessorResponse {
    id: string;
    name: string;
    email: string;
}

export interface ProfessorRequest {
    name: string;
    email: string;
    /** Required to create; null on update keeps the current password. */
    password: string | null;
}
