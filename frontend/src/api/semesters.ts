import type {
    EnrollmentPeriodRequest,
    OfferingRequest,
    OfferingResponse,
    SemesterRequest,
    SemesterResponse,
} from '../types/semester';
import { api } from './client';

export function listSemesters(): Promise<SemesterResponse[]> {
    return api<SemesterResponse[]>('/semesters');
}

export function getSemester(id: string): Promise<SemesterResponse> {
    return api<SemesterResponse>(`/semesters/${id}`);
}

export function createSemester(
    request: SemesterRequest,
): Promise<SemesterResponse> {
    return api<SemesterResponse>('/semesters', {
        method: 'POST',
        body: request,
    });
}

/** The curriculum of the semester. */
export function listOfferings(semesterId: string): Promise<OfferingResponse[]> {
    return api<OfferingResponse[]>(`/semesters/${semesterId}/offerings`);
}

export function addOffering(
    semesterId: string,
    request: OfferingRequest,
): Promise<OfferingResponse> {
    return api<OfferingResponse>(`/semesters/${semesterId}/offerings`, {
        method: 'POST',
        body: request,
    });
}

export function updateOffering(
    semesterId: string,
    offeringId: string,
    request: OfferingRequest,
): Promise<OfferingResponse> {
    return api<OfferingResponse>(
        `/semesters/${semesterId}/offerings/${offeringId}`,
        { method: 'PUT', body: request },
    );
}

export function removeOffering(
    semesterId: string,
    offeringId: string,
): Promise<void> {
    return api<void>(`/semesters/${semesterId}/offerings/${offeringId}`, {
        method: 'DELETE',
    });
}

/** Resolves the offerings and bills the students; cannot be undone. */
export function closeEnrollment(semesterId: string): Promise<SemesterResponse> {
    return api<SemesterResponse>(
        `/semesters/${semesterId}/enrollment-period/close`,
        { method: 'POST' },
    );
}

export function openEnrollment(
    semesterId: string,
    request: EnrollmentPeriodRequest,
): Promise<SemesterResponse> {
    return api<SemesterResponse>(
        `/semesters/${semesterId}/enrollment-period/open`,
        { method: 'POST', body: request },
    );
}
