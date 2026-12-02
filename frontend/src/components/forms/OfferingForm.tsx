import { addOffering, updateOffering } from '../../api/semesters';
import { useForm } from '../../hooks/useForm';
import type { ProfessorResponse } from '../../types/professor';
import type { OfferingResponse } from '../../types/semester';
import type { SubjectResponse } from '../../types/subject';
import { SelectField } from '../ui/SelectField';
import { FormModal } from './FormModal';
import { required } from './validation';

interface OfferingFormProps {
    semesterId: string;
    /** Offering to edit, or null to add one to the curriculum. */
    offering: OfferingResponse | null;
    /** Every subject; the ones already offered are left out. */
    subjects: SubjectResponse[];
    professors: ProfessorResponse[];
    /** Subjects already in the curriculum. */
    offeredSubjectIds: string[];
    onSaved: () => void;
    onClose: () => void;
}

export function OfferingForm({
    semesterId,
    offering,
    subjects,
    professors,
    offeredSubjectIds,
    onSaved,
    onClose,
}: OfferingFormProps) {
    const form = useForm({
        subjectId: offering?.subjectId ?? '',
        professorId: offering?.professorId ?? '',
    });
    const { values, errors, set } = form;

    const subjectOptions = subjects
        .filter(
            (subject) =>
                subject.id === offering?.subjectId ||
                !offeredSubjectIds.includes(subject.id),
        )
        .map((subject) => ({
            value: subject.id,
            label: `${subject.code} · ${subject.name}`,
        }));
    // The e-mail tells apart professors with the same name.
    const professorOptions = professors.map((professor) => ({
        value: professor.id,
        label: `${professor.name} · ${professor.email}`,
    }));

    async function handleSubmit() {
        const saved = await form.submit(
            (current) => ({
                subjectId: required(current.subjectId, 'Escolha a disciplina.'),
                professorId: required(
                    current.professorId,
                    'Escolha o professor.',
                ),
            }),
            (current) =>
                offering
                    ? updateOffering(semesterId, offering.id, current)
                    : addOffering(semesterId, current),
        );

        if (saved) {
            onSaved();
        }
    }

    return (
        <FormModal
            title={offering ? 'Editar oferta' : 'Ofertar disciplina'}
            error={form.error}
            saving={form.saving}
            onSubmit={handleSubmit}
            onClose={onClose}
        >
            <SelectField
                className="sm:col-span-6"
                label="Disciplina"
                options={subjectOptions}
                placeholder={
                    subjectOptions.length === 0
                        ? 'Todas as disciplinas já foram ofertadas'
                        : 'Selecione'
                }
                value={values.subjectId}
                error={errors.subjectId}
                onChange={(event) => set('subjectId', event.target.value)}
            />
            <SelectField
                className="sm:col-span-6"
                label="Professor"
                options={professorOptions}
                placeholder={
                    professorOptions.length === 0
                        ? 'Nenhum professor cadastrado'
                        : 'Selecione'
                }
                value={values.professorId}
                error={errors.professorId}
                onChange={(event) => set('professorId', event.target.value)}
            />
        </FormModal>
    );
}
