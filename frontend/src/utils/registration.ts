// Display rules of the student's registration, shared by the student pages.

import type {
    EnrollmentResponse,
    RegistrationResponse,
} from '../types/registration';
import type { SemesterResponse } from '../types/semester';
import type { Tone } from './labels';

/** What the period means for the student today. */
export function studentPeriodHint(semester: SemesterResponse): string {
    if (semester.status === 'CLOSED') {
        return 'Período encerrado. As disciplinas com menos de 3 alunos foram canceladas.';
    }

    return semester.enrollmentOpen
        ? 'Matrículas abertas: escolha até 4 disciplinas obrigatórias e 2 optativas.'
        : 'Hoje está fora das datas do período: as matrículas não podem ser alteradas.';
}

/** Whether the student can enroll, cancel or confirm today. */
export function canChange(registration: RegistrationResponse): boolean {
    return registration.semester.enrollmentOpen;
}

/**
 * Enrollments the student sees: the active ones and those cancelled with the
 * offering. Their own cancellations are history only.
 */
export function visibleEnrollments(
    registration: RegistrationResponse,
): EnrollmentResponse[] {
    return registration.enrollments.filter(
        (enrollment) =>
            enrollment.status === 'ACTIVE' ||
            enrollment.cancellationReason === 'OFFERING_CANCELLED',
    );
}

export function activeEnrollments(
    registration: RegistrationResponse,
): EnrollmentResponse[] {
    return registration.enrollments.filter(
        (enrollment) => enrollment.status === 'ACTIVE',
    );
}

/** Badge of an enrollment: enrolled, active after the closing, or cancelled. */
export function enrollmentStatus(enrollment: EnrollmentResponse): {
    label: string;
    tone: Tone;
} {
    if (enrollment.status === 'CANCELLED') {
        return { label: 'Cancelada', tone: 'danger' };
    }

    return enrollment.offeringStatus === 'ACTIVE'
        ? { label: 'Ativa', tone: 'success' }
        : { label: 'Inscrito', tone: 'brand' };
}
