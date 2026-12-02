import { professorsApi } from '../../api/professors';
import { useForm } from '../../hooks/useForm';
import type { ProfessorResponse } from '../../types/professor';
import { PasswordField } from '../ui/PasswordField';
import { TextField } from '../ui/TextField';
import { FormModal } from './FormModal';
import { checkEmail, checkPassword, required } from './validation';

interface ProfessorFormProps {
    /** Professor to edit, or null to create one. */
    professor: ProfessorResponse | null;
    onSaved: () => void;
    onClose: () => void;
}

export function ProfessorForm({
    professor,
    onSaved,
    onClose,
}: ProfessorFormProps) {
    const creating = professor === null;
    const form = useForm({
        name: professor?.name ?? '',
        email: professor?.email ?? '',
        password: '',
    });
    const { values, errors, set } = form;

    async function handleSubmit() {
        const saved = await form.submit(
            (current) => ({
                name: required(current.name, 'Informe o nome.'),
                email: checkEmail(current.email),
                password: checkPassword(current.password, creating),
            }),
            (current) => {
                const request = {
                    name: current.name,
                    email: current.email.trim(),
                    password: current.password || null,
                };

                return professor
                    ? professorsApi.update(professor.id, request)
                    : professorsApi.create(request);
            },
        );

        if (saved) {
            onSaved();
        }
    }

    return (
        <FormModal
            title={creating ? 'Novo professor' : 'Editar professor'}
            error={form.error}
            saving={form.saving}
            onSubmit={handleSubmit}
            onClose={onClose}
        >
            <TextField
                className="sm:col-span-6"
                label="Nome"
                maxLength={150}
                value={values.name}
                error={errors.name}
                onChange={(event) => set('name', event.target.value)}
            />
            <TextField
                className="sm:col-span-6"
                label="E-mail"
                type="email"
                autoComplete="off"
                value={values.email}
                error={errors.email}
                hint="Usado pelo professor para entrar no sistema."
                onChange={(event) => set('email', event.target.value)}
            />
            <PasswordField
                className="sm:col-span-6"
                label={creating ? 'Senha inicial' : 'Nova senha'}
                autoComplete="new-password"
                value={values.password}
                error={errors.password}
                hint={
                    creating
                        ? 'Entre 8 e 72 caracteres. O professor pode trocá-la depois.'
                        : 'Deixe em branco para manter a senha atual.'
                }
                onChange={(event) => set('password', event.target.value)}
            />
        </FormModal>
    );
}
