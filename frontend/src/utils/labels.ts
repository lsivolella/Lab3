// Portuguese labels and badge colors of the statuses sent by the API.

import type { EnrollmentType } from '../types/registration';
import type { OfferingStatus, SemesterStatus } from '../types/semester';

export type Tone = 'neutral' | 'brand' | 'success' | 'warning' | 'danger';

interface StatusLabel {
    label: string;
    tone: Tone;
}

export const SEMESTER_STATUS: Record<SemesterStatus, StatusLabel> = {
    PLANNING: { label: 'Em planejamento', tone: 'neutral' },
    ENROLLMENT_OPEN: { label: 'Matrículas abertas', tone: 'brand' },
    CLOSED: { label: 'Encerrado', tone: 'success' },
};

export const OFFERING_STATUS: Record<OfferingStatus, StatusLabel> = {
    OPEN: { label: 'Aberta', tone: 'brand' },
    FULL: { label: 'Lotada', tone: 'warning' },
    ACTIVE: { label: 'Ativa', tone: 'success' },
    CANCELLED: { label: 'Cancelada', tone: 'danger' },
};

export const ENROLLMENT_TYPE: Record<EnrollmentType, string> = {
    MANDATORY: 'Obrigatória',
    ELECTIVE: 'Optativa',
};
