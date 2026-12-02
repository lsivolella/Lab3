import { Plus } from 'lucide-react';
import { useState } from 'react';
import { subjectsApi } from '../api/subjects';
import { ConfirmDelete } from '../components/ConfirmDelete';
import { SubjectForm } from '../components/forms/SubjectForm';
import { PageHeader } from '../components/PageHeader';
import { RecordTable } from '../components/RecordTable';
import { Button } from '../components/ui/Button';
import { useList } from '../hooks/useList';
import type { SubjectResponse } from '../types/subject';
import { formatMoney } from '../utils/format';

/** Secretary: subjects that can be offered in the semesters (US04). */
export function SubjectsPage() {
    const { items, error, reload } = useList(subjectsApi.list);
    const [editing, setEditing] = useState<SubjectResponse | 'new' | null>(
        null,
    );
    const [deleting, setDeleting] = useState<SubjectResponse | null>(null);

    return (
        <section className="mx-auto max-w-5xl space-y-6">
            <PageHeader
                title="Disciplinas"
                description="Código, créditos e o valor cobrado do aluno em cada disciplina."
                action={
                    <Button onClick={() => setEditing('new')}>
                        <Plus className="size-4" aria-hidden="true" />
                        Nova disciplina
                    </Button>
                }
            />

            <RecordTable
                items={items}
                error={error}
                empty="Nenhuma disciplina cadastrada."
                columns={[
                    {
                        header: 'Código',
                        cell: (subject) => (
                            <span className="font-semibold">
                                {subject.code}
                            </span>
                        ),
                    },
                    { header: 'Nome', cell: (subject) => subject.name },
                    {
                        header: 'Créditos',
                        cell: (subject) => subject.credits,
                        className: 'hidden sm:table-cell',
                    },
                    {
                        header: 'Valor',
                        cell: (subject) => formatMoney(subject.price),
                        className: 'hidden sm:table-cell',
                    },
                ]}
                onEdit={setEditing}
                onDelete={setDeleting}
            />

            {editing && (
                <SubjectForm
                    subject={editing === 'new' ? null : editing}
                    onClose={() => setEditing(null)}
                    onSaved={() => {
                        setEditing(null);
                        void reload();
                    }}
                />
            )}

            {deleting && (
                <ConfirmDelete
                    title="Excluir disciplina"
                    onClose={() => setDeleting(null)}
                    onConfirm={async () => {
                        await subjectsApi.remove(deleting.id);
                        await reload();
                    }}
                >
                    Excluir <strong>{deleting.code}</strong> ({deleting.name})?
                    Ela também sai dos cursos que a incluem. Disciplinas já
                    ofertadas em algum semestre não podem ser excluídas.
                </ConfirmDelete>
            )}
        </section>
    );
}
