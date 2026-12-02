// Mirrors the backend DTOs in com.lucas.matriculas.dto.student.

export interface StudentResponse {
    id: string;
    name: string;
    email: string;
    registrationNumber: string;
    courseId: string;
    courseName: string | null;
    /** False when the account was deactivated (it had registrations). */
    active: boolean;
}

export interface StudentRequest {
    name: string;
    email: string;
    registrationNumber: string;
    courseId: string;
    /** Required to create; null on update keeps the current password. */
    password: string | null;
}
