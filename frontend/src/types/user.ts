// Mirrors the backend DTOs in com.lucas.matriculas.dto.user and dto.auth.

export type Role = 'STUDENT' | 'PROFESSOR' | 'SECRETARY';

export interface UserResponse {
    /** MongoDB ObjectId as a hex string. */
    id: string;
    name: string;
    email: string;
    role: Role;
}

export interface LoginRequest {
    email: string;
    password: string;
}

export const ROLE_LABEL: Record<Role, string> = {
    STUDENT: 'Aluno',
    PROFESSOR: 'Professor',
    SECRETARY: 'Secretaria',
};
