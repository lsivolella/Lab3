import { ArrowRight, Plus } from 'lucide-react';
import { useState } from 'react';
import { Link } from 'react-router';
import { listSemesters } from '../api/semesters';
import { SemesterForm } from '../components/forms/SemesterForm';
import { PageHeader } from '../components/PageHeader';
import { RecordTable } from '../components/RecordTable';
import { StatusBadge } from '../components/StatusBadge';
import { Button } from '../components/ui/Button';
import { useList } from '../hooks/useList';
import { formatPeriod } from '../utils/format';
import { SEMESTER_STATUS } from '../utils/labels';

/** Secretary: semesters, most recent first (US07, US08). */
export function SemestersPage() {
    const { items, error, reload } = useList(listSemesters);
    const [creating, setCreating] = useState(false);

    return (
        <section className="mx-auto max-w-5xl space-y-6">
            <PageHeader
                title="Semestres"
                description="Monte o currículo de cada semestre e abra o período de matrículas."
                action={
                    <Button onClick={() => setCreating(true)}>
                        <Plus className="size-4" aria-hidden="true" />
                        Novo semestre
                    </Button>
                }
            />

            <RecordTable
                items={items}
                error={error}
                empty="Nenhum semestre cadastrado."
                columns={[
                    {
                        header: 'Semestre',
                        cell: (semester) => (
                            <Link
                                to={`/semestres/${semester.id}`}
                                className="font-semibold hover:text-brand-600"
                            >
                                {semester.label}
                            </Link>
                        ),
                    },
                    {
                        header: 'Situação',
                        cell: (semester) => (
                            <StatusBadge
                                {...SEMESTER_STATUS[semester.status]}
                            />
                        ),
                    },
                    {
                        header: 'Período de matrículas',
                        cell: (semester) =>
                            formatPeriod(semester) ?? (
                                <span className="text-ink-400">
                                    Não definido
                                </span>
                            ),
                        className: 'hidden sm:table-cell',
                    },
                    {
                        header: 'Currículo',
                        cell: (semester) => (
                            <Link
                                to={`/semestres/${semester.id}`}
                                className="inline-flex items-center gap-1 font-semibold text-brand-600 hover:text-ink-900"
                            >
                                Abrir
                                <ArrowRight
                                    className="size-4"
                                    aria-hidden="true"
                                />
                            </Link>
                        ),
                    },
                ]}
            />

            {creating && (
                <SemesterForm
                    onClose={() => setCreating(false)}
                    onSaved={() => {
                        setCreating(false);
                        void reload();
                    }}
                />
            )}
        </section>
    );
}
