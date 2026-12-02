import { BadgeCheck, CircleDashed } from 'lucide-react';
import { useState } from 'react';
import { Link } from 'react-router';
import { cancelEnrollment, getMyRegistration } from '../api/registrations';
import { ConfirmDelete } from '../components/ConfirmDelete';
import { ConfirmRegistration } from '../components/ConfirmRegistration';
import { Notice } from '../components/Notice';
import { PageHeader } from '../components/PageHeader';
import { PeriodCard } from '../components/PeriodCard';
import { RecordTable } from '../components/RecordTable';
import { StatusBadge } from '../components/StatusBadge';
import { Button } from '../components/ui/Button';
import { useResource } from '../hooks/useResource';
import type {
    EnrollmentResponse,
    RegistrationResponse,
} from '../types/registration';
import { formatDateTime, formatMoney } from '../utils/format';
import { ENROLLMENT_TYPE } from '../utils/labels';
import {
    activeEnrollments,
    canChange,
    enrollmentStatus,
    studentPeriodHint,
    visibleEnrollments,
} from '../utils/registration';

/**
 * Student: enrollments of the semester and their totals (US14), cancelling
 * one (US13) and confirming the semester for billing (US15).
 */
export function MyRegistrationPage() {
    const registration = useResource(getMyRegistration);
    const [cancelling, setCancelling] = useState<EnrollmentResponse | null>(
        null,
    );
    const [confirming, setConfirming] = useState(false);

    const current = registration.data;
    const open = current ? canChange(current) : false;

    return (
        <section className="mx-auto max-w-5xl space-y-6">
            <PageHeader
                title="Minha matrícula"
                description="Suas disciplinas no semestre, os créditos e o valor que será cobrado."
            />

            {registration.error && <Notice>{registration.error}</Notice>}

            {current && (
                <>
                    <PeriodCard
                        semester={current.semester}
                        hint={studentPeriodHint(current.semester)}
                    />

                    <dl className="grid grid-cols-2 gap-4 lg:grid-cols-4">
                        <Stat
                            label="Obrigatórias"
                            value={`${current.mandatoryCount} de ${current.mandatoryLimit}`}
                        />
                        <Stat
                            label="Optativas"
                            value={`${current.electiveCount} de ${current.electiveLimit}`}
                        />
                        <Stat
                            label="Créditos"
                            value={String(current.totalCredits)}
                        />
                        <Stat
                            label="Valor do semestre"
                            value={formatMoney(current.totalAmount)}
                        />
                    </dl>

                    <Confirmation
                        registration={current}
                        open={open}
                        onConfirm={() => setConfirming(true)}
                    />

                    {visibleEnrollments(current).length === 0 ? (
                        <Notice>
                            Você ainda não se matriculou em nenhuma disciplina.{' '}
                            {open && (
                                <Link
                                    to="/ofertas"
                                    className="font-semibold text-brand-600 hover:text-ink-900"
                                >
                                    Ver as disciplinas ofertadas
                                </Link>
                            )}
                        </Notice>
                    ) : (
                        <RecordTable
                            items={visibleEnrollments(current).map(
                                (enrollment) => ({
                                    ...enrollment,
                                    id: `${enrollment.offeringId}-${enrollment.enrolledAt}`,
                                }),
                            )}
                            error={null}
                            empty=""
                            columns={[
                                {
                                    header: 'Disciplina',
                                    cell: (enrollment) => (
                                        <>
                                            <span className="font-semibold">
                                                {enrollment.subjectCode}
                                            </span>{' '}
                                            {enrollment.subjectName}
                                            {enrollment.cancellationReason ===
                                                'OFFERING_CANCELLED' && (
                                                <span className="block text-xs text-red-700">
                                                    Disciplina cancelada por
                                                    falta de alunos
                                                </span>
                                            )}
                                        </>
                                    ),
                                },
                                {
                                    header: 'Professor',
                                    cell: (enrollment) =>
                                        enrollment.professorName,
                                    className: 'hidden md:table-cell',
                                },
                                {
                                    header: 'Tipo',
                                    cell: (enrollment) =>
                                        ENROLLMENT_TYPE[enrollment.type],
                                    className: 'hidden sm:table-cell',
                                },
                                {
                                    header: 'Valor',
                                    cell: (enrollment) => (
                                        <span className="whitespace-nowrap">
                                            {formatMoney(enrollment.price)}
                                        </span>
                                    ),
                                    className: 'hidden sm:table-cell',
                                },
                                {
                                    header: 'Situação',
                                    cell: (enrollment) => (
                                        <StatusBadge
                                            {...enrollmentStatus(enrollment)}
                                        />
                                    ),
                                },
                            ]}
                            onDelete={open ? setCancelling : undefined}
                            deleteLabel="Cancelar matrícula"
                            readOnly={(enrollment) =>
                                enrollment.status !== 'ACTIVE'
                            }
                        />
                    )}
                </>
            )}

            {cancelling && (
                <ConfirmDelete
                    title="Cancelar matrícula"
                    confirmLabel="Cancelar matrícula"
                    dismissLabel="Voltar"
                    onClose={() => setCancelling(null)}
                    onConfirm={async () => {
                        await cancelEnrollment(cancelling.offeringId);
                        await registration.reload();
                    }}
                >
                    Cancelar sua matrícula em{' '}
                    <strong>{cancelling.subjectCode}</strong>{' '}
                    {cancelling.subjectName}? A vaga é liberada para outros
                    alunos.
                    {current?.confirmedAt &&
                        ' O sistema de cobranças receberá a nova situação.'}
                </ConfirmDelete>
            )}

            {confirming && current && (
                <ConfirmRegistration
                    registration={current}
                    onClose={() => setConfirming(false)}
                    onConfirmed={() => {
                        setConfirming(false);
                        void registration.reload();
                    }}
                />
            )}
        </section>
    );
}

function Stat({ label, value }: { label: string; value: string }) {
    return (
        <div className="rounded-3xl bg-white p-5 shadow-sm ring-1 ring-cream-200">
            <dt className="text-xs font-medium tracking-wide text-ink-500 uppercase">
                {label}
            </dt>
            <dd className="mt-1 text-2xl font-bold tracking-tight">{value}</dd>
        </div>
    );
}

/** Whether the semester is confirmed and billed, or the button to do it. */
function Confirmation({
    registration,
    open,
    onConfirm,
}: {
    registration: RegistrationResponse;
    open: boolean;
    onConfirm: () => void;
}) {
    const { confirmedAt } = registration;
    const confirmed = confirmedAt !== null;
    const Icon = confirmed ? BadgeCheck : CircleDashed;

    let text: string;

    if (confirmed) {
        text = registration.lastBilledAt
            ? `Cobrança notificada em ${formatDateTime(registration.lastBilledAt)}.`
            : 'A cobrança ainda não foi notificada.';
    } else if (open) {
        text =
            'Confirme para que o sistema de cobranças seja avisado. Matrículas não confirmadas são confirmadas no encerramento do período.';
    } else {
        text = 'Nenhuma disciplina foi confirmada neste semestre.';
    }

    return (
        <div className="flex flex-wrap items-center justify-between gap-4 rounded-3xl bg-white p-6 shadow-sm ring-1 ring-cream-200">
            <div className="flex items-start gap-4">
                <span
                    className={`grid size-11 shrink-0 place-items-center rounded-2xl ${
                        confirmed
                            ? 'bg-emerald-50 text-emerald-700'
                            : 'bg-cream-100 text-ink-500'
                    }`}
                >
                    <Icon className="size-5" aria-hidden="true" />
                </span>
                <div>
                    <h2 className="font-semibold">
                        {confirmedAt
                            ? `Matrícula confirmada em ${formatDateTime(confirmedAt)}`
                            : 'Matrícula não confirmada'}
                    </h2>
                    <p className="mt-1 text-sm text-ink-500">{text}</p>
                </div>
            </div>
            {!confirmed && open && (
                <Button
                    variant="dark"
                    disabled={activeEnrollments(registration).length === 0}
                    onClick={onConfirm}
                >
                    Confirmar matrícula
                </Button>
            )}
        </div>
    );
}
