import { enroll } from '../../api/registrations';
import { useForm } from '../../hooks/useForm';
import type {
    EnrollmentType,
    RegistrationResponse,
} from '../../types/registration';
import type { OfferingResponse } from '../../types/semester';
import { formatMoney } from '../../utils/format';
import { ENROLLMENT_TYPE } from '../../utils/labels';
import { FormModal } from './FormModal';

interface EnrollFormProps {
    offering: OfferingResponse;
    registration: RegistrationResponse;
    onSaved: () => void;
    onClose: () => void;
}

/** Enrolls the student in an offering as mandatory or elective (US12). */
export function EnrollForm({
    offering,
    registration,
    onSaved,
    onClose,
}: EnrollFormProps) {
    const free: Record<EnrollmentType, number> = {
        MANDATORY: registration.mandatoryLimit - registration.mandatoryCount,
        ELECTIVE: registration.electiveLimit - registration.electiveCount,
    };
    const limit: Record<EnrollmentType, number> = {
        MANDATORY: registration.mandatoryLimit,
        ELECTIVE: registration.electiveLimit,
    };
    const types: EnrollmentType[] = ['MANDATORY', 'ELECTIVE'];

    const form = useForm<{ type: EnrollmentType | '' }>({
        type: types.find((type) => free[type] > 0) ?? '',
    });
    const { values, errors, set } = form;

    async function handleSubmit() {
        const saved = await form.submit(
            (current) => ({
                type: current.type ? undefined : 'Escolha o tipo da matrícula.',
            }),
            (current) =>
                enroll({
                    offeringId: offering.id,
                    type: current.type as EnrollmentType,
                }),
        );

        if (saved) {
            onSaved();
        }
    }

    return (
        <FormModal
            title={`Matricular em ${offering.subjectCode}`}
            error={form.error}
            saving={form.saving}
            onSubmit={handleSubmit}
            onClose={onClose}
            submitLabel="Matricular"
        >
            <div className="rounded-2xl bg-white p-4 text-sm ring-1 ring-cream-200 sm:col-span-6">
                <p className="font-semibold">
                    {offering.subjectCode} · {offering.subjectName}
                </p>
                <p className="mt-1 text-ink-500">
                    {offering.professorName} · {offering.credits} créditos ·{' '}
                    {formatMoney(offering.price)}
                </p>
            </div>

            <fieldset className="sm:col-span-6">
                <legend className="text-sm font-medium text-ink-700">
                    Tipo da matrícula
                </legend>
                <div className="mt-2 grid gap-2 sm:grid-cols-2">
                    {types.map((type) => (
                        <label
                            key={type}
                            className="flex cursor-pointer items-start gap-3 rounded-2xl border border-cream-200 bg-white px-4 py-3 text-sm has-checked:border-brand-400 has-checked:bg-brand-300/15 has-disabled:cursor-not-allowed has-disabled:opacity-60"
                        >
                            <input
                                type="radio"
                                name="type"
                                className="mt-0.5 size-4 accent-ink-900"
                                checked={values.type === type}
                                disabled={free[type] <= 0}
                                onChange={() => set('type', type)}
                            />
                            <span>
                                <span className="block font-semibold">
                                    {ENROLLMENT_TYPE[type]}
                                </span>
                                <span className="text-ink-500">
                                    {free[type]} de {limit[type]} disponíveis
                                </span>
                            </span>
                        </label>
                    ))}
                </div>
                {errors.type && (
                    <p className="mt-1.5 text-xs text-red-600">{errors.type}</p>
                )}
            </fieldset>
        </FormModal>
    );
}
