import { coursesApi } from '../../api/courses';
import { useForm } from '../../hooks/useForm';
import type { CourseResponse } from '../../types/course';
import type { SubjectResponse } from '../../types/subject';
import { TextField } from '../ui/TextField';
import { FormModal } from './FormModal';
import { isPositiveInteger, required } from './validation';

interface CourseFormProps {
    /** Course to edit, or null to create one. */
    course: CourseResponse | null;
    /** Every subject, to choose the ones of the course. */
    subjects: SubjectResponse[];
    onSaved: () => void;
    onClose: () => void;
}

export function CourseForm({
    course,
    subjects,
    onSaved,
    onClose,
}: CourseFormProps) {
    const form = useForm({
        name: course?.name ?? '',
        credits: course ? String(course.credits) : '',
        subjectIds: course?.subjects.map((subject) => subject.id) ?? [],
    });
    const { values, errors, set } = form;

    function toggle(subjectId: string) {
        set(
            'subjectIds',
            values.subjectIds.includes(subjectId)
                ? values.subjectIds.filter((id) => id !== subjectId)
                : [...values.subjectIds, subjectId],
        );
    }

    async function handleSubmit() {
        const saved = await form.submit(
            (current) => ({
                name: required(current.name, 'Informe o nome.'),
                credits: isPositiveInteger(current.credits)
                    ? undefined
                    : 'Informe um número de créditos maior que zero.',
            }),
            (current) => {
                const request = {
                    name: current.name,
                    credits: Number(current.credits),
                    subjectIds: current.subjectIds,
                };

                return course
                    ? coursesApi.update(course.id, request)
                    : coursesApi.create(request);
            },
        );

        if (saved) {
            onSaved();
        }
    }

    return (
        <FormModal
            title={course ? 'Editar curso' : 'Novo curso'}
            error={form.error}
            saving={form.saving}
            onSubmit={handleSubmit}
            onClose={onClose}
        >
            <TextField
                className="sm:col-span-4"
                label="Nome"
                maxLength={150}
                value={values.name}
                error={errors.name}
                onChange={(event) => set('name', event.target.value)}
            />
            <TextField
                className="sm:col-span-2"
                label="Créditos"
                type="number"
                min={1}
                value={values.credits}
                error={errors.credits}
                onChange={(event) => set('credits', event.target.value)}
            />

            <fieldset className="sm:col-span-6">
                <legend className="text-sm font-medium text-ink-700">
                    Disciplinas do curso
                </legend>
                {subjects.length === 0 ? (
                    <p className="mt-2 text-sm text-ink-500">
                        Nenhuma disciplina cadastrada ainda.
                    </p>
                ) : (
                    <ul className="mt-2 grid max-h-64 gap-2 overflow-y-auto sm:grid-cols-2">
                        {subjects.map((subject) => (
                            <li key={subject.id}>
                                <label className="flex cursor-pointer items-center gap-3 rounded-2xl border border-cream-200 bg-white px-4 py-3 text-sm has-checked:border-brand-400 has-checked:bg-brand-300/15">
                                    <input
                                        type="checkbox"
                                        className="size-4 accent-ink-900"
                                        checked={values.subjectIds.includes(
                                            subject.id,
                                        )}
                                        onChange={() => toggle(subject.id)}
                                    />
                                    <span>
                                        <span className="font-semibold">
                                            {subject.code}
                                        </span>{' '}
                                        {subject.name}
                                    </span>
                                </label>
                            </li>
                        ))}
                    </ul>
                )}
                {errors.subjectIds && (
                    <p className="mt-1.5 text-xs text-red-600">
                        {errors.subjectIds}
                    </p>
                )}
            </fieldset>
        </FormModal>
    );
}
