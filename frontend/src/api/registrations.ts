import type {
    EnrollmentRequest,
    RegistrationResponse,
} from '../types/registration';
import type { OfferingResponse } from '../types/semester';
import { api } from './client';

// The logged-in student's registration in the current semester: the one with
// the period open or, when none is open, the last closed one.

export function listAvailableOfferings(): Promise<OfferingResponse[]> {
    return api<OfferingResponse[]>('/registrations/offerings');
}

export function getMyRegistration(): Promise<RegistrationResponse> {
    return api<RegistrationResponse>('/registrations/me');
}

export function enroll(
    request: EnrollmentRequest,
): Promise<RegistrationResponse> {
    return api<RegistrationResponse>('/registrations/me/enrollments', {
        method: 'POST',
        body: request,
    });
}

export function cancelEnrollment(
    offeringId: string,
): Promise<RegistrationResponse> {
    return api<RegistrationResponse>(
        `/registrations/me/enrollments/${offeringId}`,
        { method: 'DELETE' },
    );
}

export function confirmRegistration(): Promise<RegistrationResponse> {
    return api<RegistrationResponse>('/registrations/me/confirm', {
        method: 'POST',
    });
}
