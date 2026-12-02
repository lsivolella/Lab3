import { Search } from 'lucide-react';
import { useState } from 'react';
import {
    getMyRegistration,
    listAvailableOfferings,
} from '../api/registrations';
import { EnrollForm } from '../components/forms/EnrollForm';
import { Notice } from '../components/Notice';
import { PageHeader } from '../components/PageHeader';
import { PeriodCard } from '../components/PeriodCard';
import { RecordTable } from '../components/RecordTable';
import { StatusBadge } from '../components/StatusBadge';
import { Button } from '../components/ui/Button';
import { TextField } from '../components/ui/TextField';
import { useList } from '../hooks/useList';
import { useResource } from '../hooks/useResource';
import type { OfferingResponse } from '../types/semester';
import { formatMoney } from '../utils/format';
import { ENROLLMENT_TYPE, OFFERING_STATUS } from '../utils/labels';
import { canChange, studentPeriodHint } from '../utils/registration';

/** Student: offerings of the semester (US11) and enrolling in one (US12). */
export function AvailableOfferingsPage() {
    const registration = useResource(getMyRegistration);
    const offerings = useList(listAvailableOfferings);
    const [search, setSearch] = useState('');
    const [enrolling, setEnrolling] = useState<OfferingResponse | null>(null);

    const current = registration.data;
    const term = search.trim().toLowerCase();
    const shown = offerings.items?.filter(
        (offering) =>
            offering.subjectCode.toLowerCase().includes(term) ||
            offering.subjectName.toLowerCase().includes(term),
    );

    // Enrolling only while the period is open today.
    const open = current ? canChange(current) : false;

    /** The student's enrollment in the offering, or the button to enroll. */
    function enrollCell(offering: OfferingResponse) {
        const mine = current?.enrollments.find(
            (item) =>
                item.offeringId === offering.id && item.status === 'ACTIVE',
        );

        if (mine) {
            return (
                <StatusBadge
                    label={`Inscrito · ${ENROLLMENT_TYPE[mine.type]}`}
                    tone="success"
                />
            );
        }

        return (
            <Button
                size="sm"
                disabled={offering.status !== 'OPEN'}
                onClick={() => setEnrolling(offering)}
            >
                {offering.status === 'FULL' ? 'Lotada' : 'Matricular'}
            </Button>
        );
    }

    return (
        <section className="mx-auto max-w-5xl space-y-6">
            <PageHeader
                title="Disciplinas ofertadas"
                description="Escolha as disciplinas do semestre e veja as vagas restantes de cada uma."
            />

            {registration.error ? (
                <Notice>{registration.error}</Notice>
            ) : (
                <>
                    {current && (
                        <PeriodCard
                            semester={current.semester}
                            hint={studentPeriodHint(current.semester)}
                        />
                    )}

                    <TextField
                        label="Buscar"
                        type="search"
                        placeholder="Código ou nome da disciplina"
                        value={search}
                        onChange={(event) => setSearch(event.target.value)}
                        trailing={
                            <Search
                                className="mr-3 size-4 text-ink-400"
                                aria-hidden="true"
                            />
                        }
                    />

                    <RecordTable
                        items={current ? (shown ?? null) : null}
                        error={offerings.error}
                        empty={
                            term
                                ? 'Nenhuma disciplina encontrada.'
                                : 'Nenhuma disciplina ofertada neste semestre.'
                        }
                        columns={[
                            {
                                header: 'Disciplina',
                                cell: (offering) => (
                                    <>
                                        <span className="font-semibold">
                                            {offering.subjectCode}
                                        </span>{' '}
                                        {offering.subjectName}
                                        <span className="block text-xs text-ink-500 md:hidden">
                                            {offering.professorName}
                                        </span>
                                    </>
                                ),
                            },
                            {
                                header: 'Professor',
                                cell: (offering) => offering.professorName,
                                className: 'hidden md:table-cell',
                            },
                            {
                                header: 'Créditos',
                                cell: (offering) => offering.credits,
                                className: 'hidden lg:table-cell',
                            },
                            {
                                header: 'Valor',
                                cell: (offering) => (
                                    <span className="whitespace-nowrap">
                                        {formatMoney(offering.price)}
                                    </span>
                                ),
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
                                // On phones the "Matrícula" button already
                                // says when an offering is full.
                                className: open
                                    ? 'hidden sm:table-cell'
                                    : undefined,
                            },
                            ...(open
                                ? [
                                      {
                                          header: 'Matrícula',
                                          cell: (offering: OfferingResponse) =>
                                              enrollCell(offering),
                                      },
                                  ]
                                : []),
                        ]}
                    />
                </>
            )}

            {enrolling && current && (
                <EnrollForm
                    offering={enrolling}
                    registration={current}
                    onClose={() => setEnrolling(null)}
                    onSaved={() => {
                        setEnrolling(null);
                        void registration.reload();
                        void offerings.reload();
                    }}
                />
            )}
        </section>
    );
}
