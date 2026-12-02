import { ArrowLeft, CalendarCheck, Plus } from 'lucide-react';
import { useCallback, useState } from 'react';
import { Link, useParams } from 'react-router';
import { professorsApi } from '../api/professors';
import { getSemester, listOfferings, removeOffering } from '../api/semesters';
import { subjectsApi } from '../api/subjects';
import { ConfirmDelete } from '../components/ConfirmDelete';
import { EnrollmentPeriodForm } from '../components/forms/EnrollmentPeriodForm';
import { OfferingForm } from '../components/forms/OfferingForm';
import { PageHeader } from '../components/PageHeader';
import { RecordTable } from '../components/RecordTable';
import { StatusBadge } from '../components/StatusBadge';
import { Alert } from '../components/ui/Alert';
import { Button } from '../components/ui/Button';
import { useList } from '../hooks/useList';
import { useResource } from '../hooks/useResource';
import type { OfferingResponse, SemesterResponse } from '../types/semester';
import { formatPeriod } from '../utils/format';
import { OFFERING_STATUS, SEMESTER_STATUS } from '../utils/labels';

/** What the secretary can do with the period, by the semester status. */
function periodHint(semester: SemesterResponse, offerings: number): string {
    switch (semester.status) {
        case 'PLANNING':
            return offerings === 0
                ? 'Oferte ao menos uma disciplina para abrir o período de matrículas.'
                : 'Ao abrir o período, o currículo fica fechado para mudanças.';
        case 'ENROLLMENT_OPEN':
            return semester.enrollmentOpen
                ? 'Os alunos podem se matricular hoje.'
                : 'Hoje está fora das datas do período: os alunos não podem se matricular.';
        case 'CLOSED':
            return 'Período encerrado. As disciplinas com menos de 3 alunos foram canceladas.';
    }
}

/**
 * Secretary: curriculum of a semester (US07), its enrollment period (US08)
 * and the enrolled students and remaining seats of each offering (US10).
 */
export function SemesterPage() {
    const { id = '' } = useParams();
    const semester = useResource(useCallback(() => getSemester(id), [id]));
    const offerings = useList(useCallback(() => listOfferings(id), [id]));
    const subjects = useList(subjectsApi.list);
    const professors = useList(professorsApi.list);

    const [editing, setEditing] = useState<OfferingResponse | 'new' | null>(
        null,
    );
    const [removing, setRemoving] = useState<OfferingResponse | null>(null);
    const [opening, setOpening] = useState(false);

    const current = semester.data;
    const planning = current?.status === 'PLANNING';
    const optionsLoaded = subjects.items && professors.items;

    if (semester.error) {
        return (
            <section className="mx-auto max-w-5xl space-y-6">
                <BackLink />
                <Alert>Semestre não encontrado.</Alert>
            </section>
        );
    }

    return (
        <section className="mx-auto max-w-5xl space-y-6">
            <BackLink />

            <PageHeader
                title={current ? `Semestre ${current.label}` : 'Semestre'}
                description="Disciplinas ofertadas, professores, alunos matriculados e vagas restantes."
                action={
                    planning && (
                        <Button
                            disabled={!optionsLoaded}
                            onClick={() => setEditing('new')}
                        >
                            <Plus className="size-4" aria-hidden="true" />
                            Ofertar disciplina
                        </Button>
                    )
                }
            />

            {current && (
                <div className="flex flex-wrap items-center justify-between gap-4 rounded-3xl bg-white p-6 shadow-sm ring-1 ring-cream-200">
                    <div className="flex items-start gap-4">
                        <span className="grid size-11 shrink-0 place-items-center rounded-2xl bg-ink-900 text-brand-400">
                            <CalendarCheck
                                className="size-5"
                                aria-hidden="true"
                            />
                        </span>
                        <div className="space-y-1">
                            <div className="flex flex-wrap items-center gap-2">
                                <h2 className="font-semibold">
                                    Período de matrículas
                                </h2>
                                <StatusBadge
                                    {...SEMESTER_STATUS[current.status]}
                                />
                            </div>
                            {formatPeriod(current) && (
                                <p className="text-sm">
                                    {formatPeriod(current)}
                                </p>
                            )}
                            <p className="text-sm text-ink-500">
                                {periodHint(
                                    current,
                                    offerings.items?.length ?? 0,
                                )}
                            </p>
                        </div>
                    </div>
                    {planning && (
                        <Button
                            variant="dark"
                            disabled={!offerings.items?.length}
                            onClick={() => setOpening(true)}
                        >
                            Abrir período de matrículas
                        </Button>
                    )}
                </div>
            )}

            <RecordTable
                items={offerings.items}
                error={offerings.error ?? subjects.error ?? professors.error}
                empty="Nenhuma disciplina ofertada neste semestre."
                columns={[
                    {
                        header: 'Disciplina',
                        cell: (offering) => (
                            <>
                                <span className="font-semibold">
                                    {offering.subjectCode}
                                </span>{' '}
                                {offering.subjectName}
                            </>
                        ),
                    },
                    {
                        header: 'Professor',
                        cell: (offering) => offering.professorName,
                        className: 'hidden md:table-cell',
                    },
                    {
                        header: 'Matriculados',
                        cell: (offering) => offering.enrolledCount,
                        className: 'hidden sm:table-cell',
                    },
                    {
                        header: 'Vagas',
                        cell: (offering) => offering.remainingSeats,
                    },
                    {
                        header: 'Situação',
                        cell: (offering) => (
                            <StatusBadge
                                {...OFFERING_STATUS[offering.status]}
                            />
                        ),
                    },
                ]}
                onEdit={planning ? setEditing : undefined}
                onDelete={planning ? setRemoving : undefined}
            />

            {editing && current && subjects.items && professors.items && (
                <OfferingForm
                    semesterId={current.id}
                    offering={editing === 'new' ? null : editing}
                    subjects={subjects.items}
                    professors={professors.items}
                    offeredSubjectIds={
                        offerings.items?.map(
                            (offering) => offering.subjectId,
                        ) ?? []
                    }
                    onClose={() => setEditing(null)}
                    onSaved={() => {
                        setEditing(null);
                        void offerings.reload();
                    }}
                />
            )}

            {removing && current && (
                <ConfirmDelete
                    title="Remover do currículo"
                    confirmLabel="Remover"
                    onClose={() => setRemoving(null)}
                    onConfirm={async () => {
                        await removeOffering(current.id, removing.id);
                        await offerings.reload();
                    }}
                >
                    Remover <strong>{removing.subjectCode}</strong>{' '}
                    {removing.subjectName} do currículo de {current.label}?
                </ConfirmDelete>
            )}

            {opening && current && (
                <EnrollmentPeriodForm
                    semester={current}
                    onClose={() => setOpening(false)}
                    onSaved={() => {
                        setOpening(false);
                        void semester.reload();
                        void offerings.reload();
                    }}
                />
            )}
        </section>
    );
}

function BackLink() {
    return (
        <Link
            to="/semestres"
            className="inline-flex items-center gap-1.5 text-sm font-medium text-ink-500 hover:text-ink-900"
        >
            <ArrowLeft className="size-4" aria-hidden="true" />
            Semestres
        </Link>
    );
}
