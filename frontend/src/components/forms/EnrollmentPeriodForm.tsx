import { openEnrollment } from '../../api/semesters';
import { useForm } from '../../hooks/useForm';
import type { SemesterResponse } from '../../types/semester';
import { todayIso } from '../../utils/format';
import { TextField } from '../ui/TextField';
import { FormModal } from './FormModal';
import { required } from './validation';

interface EnrollmentPeriodFormProps {
    semester: SemesterResponse;
    onSaved: () => void;
    onClose: () => void;
}

/** Opens the enrollment period of a semester in planning (US08). */
export function EnrollmentPeriodForm({
    semester,
    onSaved,
    onClose,
}: EnrollmentPeriodFormProps) {
    const form = useForm({ enrollmentStart: todayIso(), enrollmentEnd: '' });
    const { values, errors, set } = form;

    async function handleSubmit() {
        const saved = await form.submit(
            (current) => {
                const end = required(
                    current.enrollmentEnd,
                    'Informe a data de término.',
                );

                return {
                    enrollmentStart: required(
                        current.enrollmentStart,
                        'Informe a data de início.',
                    ),
                    enrollmentEnd:
                        end ??
                        (current.enrollmentStart &&
                        current.enrollmentEnd <= current.enrollmentStart
                            ? 'A data de término deve ser posterior à de início.'
                            : undefined),
                };
            },
            (current) => openEnrollment(semester.id, current),
        );

        if (saved) {
            onSaved();
        }
    }

    return (
        <FormModal
            title={`Abrir matrículas de ${semester.label}`}
            error={form.error}
            saving={form.saving}
            onSubmit={handleSubmit}
            onClose={onClose}
            submitLabel="Abrir período"
        >
            <p className="text-sm text-ink-500 sm:col-span-6">
                Depois de aberto o período, o currículo não pode mais ser
                alterado. Os alunos se matriculam entre as datas abaixo.
            </p>
            <TextField
                className="sm:col-span-3"
                label="Início"
                type="date"
                value={values.enrollmentStart}
                error={errors.enrollmentStart}
                onChange={(event) => set('enrollmentStart', event.target.value)}
            />
            <TextField
                className="sm:col-span-3"
                label="Término"
                type="date"
                min={values.enrollmentStart || undefined}
                value={values.enrollmentEnd}
                error={errors.enrollmentEnd}
                onChange={(event) => set('enrollmentEnd', event.target.value)}
            />
        </FormModal>
    );
}
