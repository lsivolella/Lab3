import { Plus } from 'lucide-react';
import { useState } from 'react';
import { professorsApi } from '../api/professors';
import { ConfirmDelete } from '../components/ConfirmDelete';
import { ProfessorForm } from '../components/forms/ProfessorForm';
import { PageHeader } from '../components/PageHeader';
import { RecordTable } from '../components/RecordTable';
import { Button } from '../components/ui/Button';
import { useList } from '../hooks/useList';
import type { ProfessorResponse } from '../types/professor';

/** Secretary: professor accounts (US05). */
export function ProfessorsPage() {
    const { items, error, reload } = useList(professorsApi.list);
    const [editing, setEditing] = useState<ProfessorResponse | 'new' | null>(
        null,
    );
    const [deleting, setDeleting] = useState<ProfessorResponse | null>(null);

    return (
        <section className="mx-auto max-w-5xl space-y-6">
            <PageHeader
                title="Professores"
                description="Contas dos professores, criadas com uma senha inicial."
                action={
                    <Button onClick={() => setEditing('new')}>
                        <Plus className="size-4" aria-hidden="true" />
                        Novo professor
                    </Button>
                }
            />

            <RecordTable
                items={items}
                error={error}
                empty="Nenhum professor cadastrado."
                columns={[
                    {
                        header: 'Nome',
                        cell: (professor) => (
                            <span className="font-semibold">
                                {professor.name}
                            </span>
                        ),
                    },
                    {
                        header: 'E-mail',
                        cell: (professor) => professor.email,
                        className: 'hidden sm:table-cell',
                    },
                ]}
                onEdit={setEditing}
                onDelete={setDeleting}
            />

            {editing && (
                <ProfessorForm
                    professor={editing === 'new' ? null : editing}
                    onClose={() => setEditing(null)}
                    onSaved={() => {
                        setEditing(null);
                        void reload();
                    }}
                />
            )}

            {deleting && (
                <ConfirmDelete
                    title="Excluir professor"
                    onClose={() => setDeleting(null)}
                    onConfirm={async () => {
                        await professorsApi.remove(deleting.id);
                        await reload();
                    }}
                >
                    Excluir <strong>{deleting.name}</strong>? Quem leciona em um
                    semestre em andamento não pode ser excluído; quem lecionou
                    apenas em semestres encerrados tem a conta desativada, para
                    manter o histórico.
                </ConfirmDelete>
            )}
        </section>
    );
}
