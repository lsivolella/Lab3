import { Plus } from 'lucide-react';
import { useState } from 'react';
import { coursesApi } from '../api/courses';
import { subjectsApi } from '../api/subjects';
import { ConfirmDelete } from '../components/ConfirmDelete';
import { CourseForm } from '../components/forms/CourseForm';
import { PageHeader } from '../components/PageHeader';
import { RecordTable } from '../components/RecordTable';
import { Button } from '../components/ui/Button';
import { useList } from '../hooks/useList';
import type { CourseResponse } from '../types/course';

/** Secretary: courses and the subjects of each one (US03). */
export function CoursesPage() {
    const { items, error, reload } = useList(coursesApi.list);
    const subjects = useList(subjectsApi.list);
    const [editing, setEditing] = useState<CourseResponse | 'new' | null>(null);
    const [deleting, setDeleting] = useState<CourseResponse | null>(null);

    return (
        <section className="mx-auto max-w-5xl space-y-6">
            <PageHeader
                title="Cursos"
                description="Cada curso tem um número de créditos e as disciplinas que o compõem."
                action={
                    <Button
                        disabled={!subjects.items}
                        onClick={() => setEditing('new')}
                    >
                        <Plus className="size-4" aria-hidden="true" />
                        Novo curso
                    </Button>
                }
            />

            <RecordTable
                items={items}
                error={error ?? subjects.error}
                empty="Nenhum curso cadastrado."
                columns={[
                    {
                        header: 'Curso',
                        cell: (course) => (
                            <span className="font-semibold">{course.name}</span>
                        ),
                    },
                    {
                        header: 'Créditos',
                        cell: (course) => course.credits,
                        className: 'hidden sm:table-cell',
                    },
                    {
                        header: 'Disciplinas',
                        cell: (course) =>
                            course.subjects.length === 0 ? (
                                <span className="text-ink-400">Nenhuma</span>
                            ) : (
                                <ul className="flex flex-wrap gap-1.5">
                                    {course.subjects.map((subject) => (
                                        <li
                                            key={subject.id}
                                            title={subject.name}
                                            className="rounded-full bg-cream-100 px-2.5 py-1 text-xs font-medium"
                                        >
                                            {subject.code}
                                        </li>
                                    ))}
                                </ul>
                            ),
                    },
                ]}
                onEdit={setEditing}
                onDelete={setDeleting}
            />

            {editing && subjects.items && (
                <CourseForm
                    course={editing === 'new' ? null : editing}
                    subjects={subjects.items}
                    onClose={() => setEditing(null)}
                    onSaved={() => {
                        setEditing(null);
                        void reload();
                    }}
                />
            )}

            {deleting && (
                <ConfirmDelete
                    title="Excluir curso"
                    onClose={() => setDeleting(null)}
                    onConfirm={async () => {
                        await coursesApi.remove(deleting.id);
                        await reload();
                    }}
                >
                    Excluir o curso <strong>{deleting.name}</strong>? Cursos com
                    alunos vinculados não podem ser excluídos.
                </ConfirmDelete>
            )}
        </section>
    );
}
