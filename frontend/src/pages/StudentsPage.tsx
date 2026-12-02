import { Plus } from 'lucide-react';
import { useState } from 'react';
import { coursesApi } from '../api/courses';
import { studentsApi } from '../api/students';
import { ConfirmDelete } from '../components/ConfirmDelete';
import { StudentForm } from '../components/forms/StudentForm';
import { PageHeader } from '../components/PageHeader';
import { RecordTable } from '../components/RecordTable';
import { Button } from '../components/ui/Button';
import { useList } from '../hooks/useList';
import type { StudentResponse } from '../types/student';

/** Secretary: student accounts (US06). */
export function StudentsPage() {
    const { items, error, reload } = useList(studentsApi.list);
    const courses = useList(coursesApi.list);
    const [editing, setEditing] = useState<StudentResponse | 'new' | null>(
        null,
    );
    const [deleting, setDeleting] = useState<StudentResponse | null>(null);

    return (
        <section className="mx-auto max-w-5xl space-y-6">
            <PageHeader
                title="Alunos"
                description="Contas dos alunos, cada um vinculado a um curso."
                action={
                    <Button
                        disabled={!courses.items}
                        onClick={() => setEditing('new')}
                    >
                        <Plus className="size-4" aria-hidden="true" />
                        Novo aluno
                    </Button>
                }
            />

            <RecordTable
                items={items}
                error={error ?? courses.error}
                empty="Nenhum aluno cadastrado."
                columns={[
                    {
                        header: 'Nome',
                        cell: (student) => (
                            <span>
                                <span className="block font-semibold">
                                    {student.name}
                                </span>
                                <span className="text-xs text-ink-500">
                                    {student.email}
                                </span>
                            </span>
                        ),
                    },
                    {
                        header: 'Matrícula',
                        cell: (student) => student.registrationNumber,
                        className: 'hidden sm:table-cell',
                    },
                    {
                        header: 'Curso',
                        cell: (student) => student.courseName ?? '—',
                        className: 'hidden md:table-cell',
                    },
                    {
                        header: 'Situação',
                        cell: (student) =>
                            student.active ? (
                                <span className="rounded-full bg-emerald-50 px-2.5 py-1 text-xs font-medium text-emerald-700">
                                    Ativo
                                </span>
                            ) : (
                                <span className="rounded-full bg-cream-100 px-2.5 py-1 text-xs font-medium text-ink-500">
                                    Desativado
                                </span>
                            ),
                    },
                ]}
                onEdit={setEditing}
                onDelete={setDeleting}
                readOnly={(student) => !student.active}
            />

            {editing && courses.items && (
                <StudentForm
                    student={editing === 'new' ? null : editing}
                    courses={courses.items}
                    onClose={() => setEditing(null)}
                    onSaved={() => {
                        setEditing(null);
                        void reload();
                    }}
                />
            )}

            {deleting && (
                <ConfirmDelete
                    title="Excluir aluno"
                    onClose={() => setDeleting(null)}
                    onConfirm={async () => {
                        await studentsApi.remove(deleting.id);
                        await reload();
                    }}
                >
                    Excluir <strong>{deleting.name}</strong>? Um aluno com
                    matrículas em semestres anteriores tem a conta desativada
                    (não consegue mais entrar); quem está matriculado no
                    semestre em andamento não pode ser excluído.
                </ConfirmDelete>
            )}
        </section>
    );
}
