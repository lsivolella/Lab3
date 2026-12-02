// Mirrors the backend DTOs in com.lucas.matriculas.dto.registration.

import type { OfferingStatus, SemesterResponse } from './semester';

export type EnrollmentType = 'MANDATORY' | 'ELECTIVE';

export type EnrollmentStatus = 'ACTIVE' | 'CANCELLED';

export type CancellationReason = 'STUDENT_REQUEST' | 'OFFERING_CANCELLED';

export interface EnrollmentResponse {
    offeringId: string;
    subjectCode: string;
    subjectName: string;
    credits: number;
    price: number;
    professorName: string | null;
    type: EnrollmentType;
    status: EnrollmentStatus;
    cancellationReason: CancellationReason | null;
    offeringStatus: OfferingStatus | null;
    enrolledAt: string;
    cancelledAt: string | null;
}

export interface RegistrationResponse {
    /** Null until the first enrollment of the student in the semester. */
    id: string | null;
    semester: SemesterResponse;
    enrollments: EnrollmentResponse[];
    mandatoryCount: number;
    mandatoryLimit: number;
    electiveCount: number;
    electiveLimit: number;
    totalCredits: number;
    totalAmount: number;
    confirmedAt: string | null;
    /** When billing received the student's current situation. */
    lastBilledAt: string | null;
}

export interface EnrollmentRequest {
    offeringId: string;
    type: EnrollmentType;
}
