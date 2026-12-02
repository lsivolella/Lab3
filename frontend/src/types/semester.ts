// Mirrors the backend DTOs in com.lucas.matriculas.dto.semester.

export type SemesterStatus = 'PLANNING' | 'ENROLLMENT_OPEN' | 'CLOSED';

export type OfferingStatus = 'OPEN' | 'FULL' | 'ACTIVE' | 'CANCELLED';

export interface SemesterResponse {
    id: string;
    year: number;
    term: number;
    /** e.g. "2027/1" */
    label: string;
    /** ISO dates (yyyy-mm-dd), null before the period is opened. */
    enrollmentStart: string | null;
    enrollmentEnd: string | null;
    status: SemesterStatus;
    /** Whether students can enroll today. */
    enrollmentOpen: boolean;
    closedAt: string | null;
}

export interface SemesterRequest {
    year: number;
    term: number;
}

export interface OfferingResponse {
    id: string;
    semesterId: string;
    semesterLabel: string;
    subjectId: string;
    subjectCode: string;
    subjectName: string;
    credits: number;
    price: number;
    professorId: string;
    professorName: string;
    enrolledCount: number;
    remainingSeats: number;
    status: OfferingStatus;
}

export interface OfferingRequest {
    subjectId: string;
    professorId: string;
}

export interface EnrollmentPeriodRequest {
    enrollmentStart: string;
    enrollmentEnd: string;
}
