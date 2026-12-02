import { studentsApi } from '../../api/students';
import { useForm } from '../../hooks/useForm';
import type { CourseResponse } from '../../types/course';
import type { StudentResponse } from '../../types/student';
import { PasswordField } from '../ui/PasswordField';
import { SelectField } from '../ui/SelectField';
import { TextField } from '../ui/TextField';
import { FormModal } from './FormModal';
import { checkEmail, checkPassword, required } from './validation';

interface StudentFormProps {
    /** Student to edit, or null to create one. */
    student: StudentResponse | null;
    courses: CourseResponse[];
    onSaved: () => void;
    onClose: () => void;
}

export function StudentForm({
    student,
    courses,
    onSaved,
    onClose,
}: StudentFormProps) {
    const creating = student === null;
    const form = useForm({
        name: student?.name ?? '',
        email: student?.email ?? '',
        registrationNumber: student?.registrationNumber ?? '',
        courseId: student?.courseId ?? '',
        password: '',
    });
    const { values, errors, set } = form;

    async function handleSubmit() {
        const saved = await form.submit(
            (current) => ({
                name: required(current.name, 'Informe o nome.'),
                email: checkEmail(current.email),
                registrationNumber: required(
                    current.registrationNumber,
                    'Informe o número de matrícula.',
                ),
                courseId: required(current.courseId, 'Escolha o curso.'),
                password: checkPassword(current.password, creating),
            }),
            (current) => {
                const request = {
                    name: current.name,
                    email: current.email.trim(),
                    registrationNumber: current.registrationNumber,
                    courseId: current.courseId,
                    password: current.password || null,
                };

                return student
                    ? studentsApi.update(student.id, request)
                    : studentsApi.create(request);
            },
        );

        if (saved) {
            onSaved();
        }
    }

    return (
        <FormModal
            title={creating ? 'Novo aluno' : 'Editar aluno'}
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
                className="sm:col-span-4"
                label="E-mail"
                type="email"
                autoComplete="off"
                value={values.email}
                error={errors.email}
                hint="Usado pelo aluno para entrar no sistema."
                onChange={(event) => set('email', event.target.value)}
            />
            <TextField
                className="sm:col-span-2"
                label="Matrícula"
                maxLength={20}
                value={values.registrationNumber}
                error={errors.registrationNumber}
                onChange={(event) =>
                    set('registrationNumber', event.target.value)
                }
            />
            <SelectField
                className="sm:col-span-6"
                label="Curso"
                options={courses.map((course) => ({
                    value: course.id,
                    label: course.name,
                }))}
                placeholder="Escolha o curso"
                value={values.courseId}
                error={errors.courseId}
                onChange={(event) => set('courseId', event.target.value)}
            />
            <PasswordField
                className="sm:col-span-6"
                label={creating ? 'Senha inicial' : 'Nova senha'}
                autoComplete="new-password"
                value={values.password}
                error={errors.password}
                hint={
                    creating
                        ? 'Entre 8 e 72 caracteres. O aluno pode trocá-la depois.'
                        : 'Deixe em branco para manter a senha atual.'
                }
                onChange={(event) => set('password', event.target.value)}
            />
        </FormModal>
    );
}
