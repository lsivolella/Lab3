import { createSemester } from '../../api/semesters';
import { useForm } from '../../hooks/useForm';
import { SelectField } from '../ui/SelectField';
import { TextField } from '../ui/TextField';
import { FormModal } from './FormModal';
import { required } from './validation';

const TERMS = [
    { value: '1', label: '1º semestre' },
    { value: '2', label: '2º semestre' },
];

interface SemesterFormProps {
    onSaved: () => void;
    onClose: () => void;
}

/** Creates a semester; it starts in planning, with an empty curriculum. */
export function SemesterForm({ onSaved, onClose }: SemesterFormProps) {
    const form = useForm({
        year: String(new Date().getFullYear()),
        term: '',
    });
    const { values, errors, set } = form;

    async function handleSubmit() {
        const saved = await form.submit(
            (current) => {
                const year = Number(current.year);

                return {
                    year:
                        /^\d{4}$/.test(current.year.trim()) &&
                        year >= 2000 &&
                        year <= 2100
                            ? undefined
                            : 'Informe um ano entre 2000 e 2100.',
                    term: required(current.term, 'Escolha o semestre.'),
                };
            },
            (current) =>
                createSemester({
                    year: Number(current.year),
                    term: Number(current.term),
                }),
        );

        if (saved) {
            onSaved();
        }
    }

    return (
        <FormModal
            title="Novo semestre"
            error={form.error}
            saving={form.saving}
            onSubmit={handleSubmit}
            onClose={onClose}
        >
            <TextField
                className="sm:col-span-3"
                label="Ano"
                type="number"
                min={2000}
                max={2100}
                value={values.year}
                error={errors.year}
                onChange={(event) => set('year', event.target.value)}
            />
            <SelectField
                className="sm:col-span-3"
                label="Semestre"
                options={TERMS}
                value={values.term}
                error={errors.term}
                onChange={(event) => set('term', event.target.value)}
            />
        </FormModal>
    );
}
