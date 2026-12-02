import { subjectsApi } from '../../api/subjects';
import { useForm } from '../../hooks/useForm';
import type { SubjectResponse } from '../../types/subject';
import { MoneyField } from '../ui/MoneyField';
import { TextField } from '../ui/TextField';
import { FormModal } from './FormModal';
import { isPositiveInteger, required } from './validation';

interface SubjectFormProps {
    /** Subject to edit, or null to create one. */
    subject: SubjectResponse | null;
    onSaved: () => void;
    onClose: () => void;
}

export function SubjectForm({ subject, onSaved, onClose }: SubjectFormProps) {
    const form = useForm({
        code: subject?.code ?? '',
        name: subject?.name ?? '',
        credits: subject ? String(subject.credits) : '',
        price: subject ? subject.price.toFixed(2) : '',
    });
    const { values, errors, set } = form;

    async function handleSubmit() {
        const saved = await form.submit(
            (current) => ({
                code: required(current.code, 'Informe o código.'),
                name: required(current.name, 'Informe o nome.'),
                credits: isPositiveInteger(current.credits)
                    ? undefined
                    : 'Informe um número de créditos maior que zero.',
                price: required(current.price, 'Informe o valor.'),
            }),
            (current) => {
                const request = {
                    code: current.code,
                    name: current.name,
                    credits: Number(current.credits),
                    price: current.price,
                };

                return subject
                    ? subjectsApi.update(subject.id, request)
                    : subjectsApi.create(request);
            },
        );

        if (saved) {
            onSaved();
        }
    }

    return (
        <FormModal
            title={subject ? 'Editar disciplina' : 'Nova disciplina'}
            error={form.error}
            saving={form.saving}
            onSubmit={handleSubmit}
            onClose={onClose}
        >
            <TextField
                className="sm:col-span-2"
                label="Código"
                maxLength={20}
                value={values.code}
                error={errors.code}
                onChange={(event) =>
                    set('code', event.target.value.toUpperCase())
                }
            />
            <TextField
                className="sm:col-span-4"
                label="Nome"
                maxLength={150}
                value={values.name}
                error={errors.name}
                onChange={(event) => set('name', event.target.value)}
            />
            <TextField
                className="sm:col-span-3"
                label="Créditos"
                type="number"
                min={1}
                value={values.credits}
                error={errors.credits}
                onChange={(event) => set('credits', event.target.value)}
            />
            <MoneyField
                className="sm:col-span-3"
                label="Valor (R$)"
                hint="Cobrado do aluno matriculado."
                value={values.price}
                error={errors.price}
                onValueChange={(value) => set('price', value)}
            />
        </FormModal>
    );
}
