import { useState } from 'react';
import { confirmRegistration } from '../api/registrations';
import type { RegistrationResponse } from '../types/registration';
import { toMessage } from '../utils/errors';
import { formatMoney } from '../utils/format';
import { ENROLLMENT_TYPE } from '../utils/labels';
import { activeEnrollments } from '../utils/registration';
import { Alert } from './ui/Alert';
import { Button } from './ui/Button';
import { Modal } from './ui/Modal';

interface ConfirmRegistrationProps {
    registration: RegistrationResponse;
    onConfirmed: () => void;
    onClose: () => void;
}

/** Summary of the semester before the student confirms it (US15). */
export function ConfirmRegistration({
    registration,
    onConfirmed,
    onClose,
}: ConfirmRegistrationProps) {
    const [saving, setSaving] = useState(false);
    const [error, setError] = useState<string | null>(null);

    async function handleConfirm() {
        setSaving(true);
        setError(null);

        try {
            await confirmRegistration();
            onConfirmed();
        } catch (caught) {
            setError(toMessage(caught));
            setSaving(false);
        }
    }

    return (
        <Modal
            title={`Confirmar matrícula de ${registration.semester.label}`}
            onClose={onClose}
        >
            <div className="space-y-5 text-sm">
                {error && <Alert>{error}</Alert>}

                <ul className="divide-y divide-cream-100 rounded-2xl bg-white ring-1 ring-cream-200">
                    {activeEnrollments(registration).map((enrollment) => (
                        <li
                            key={enrollment.offeringId}
                            className="flex items-start justify-between gap-4 px-4 py-3"
                        >
                            <span>
                                <span className="font-semibold">
                                    {enrollment.subjectCode}
                                </span>{' '}
                                {enrollment.subjectName}
                                <span className="block text-xs text-ink-500">
                                    {ENROLLMENT_TYPE[enrollment.type]} ·{' '}
                                    {enrollment.credits} créditos
                                </span>
                            </span>
                            <span className="whitespace-nowrap">
                                {formatMoney(enrollment.price)}
                            </span>
                        </li>
                    ))}
                    <li className="flex justify-between gap-4 px-4 py-3 font-semibold">
                        <span>
                            Total · {registration.totalCredits} créditos
                        </span>
                        <span>{formatMoney(registration.totalAmount)}</span>
                    </li>
                </ul>

                <p className="text-ink-500">
                    Ao confirmar, o sistema de cobranças é avisado. Enquanto o
                    período estiver aberto, você ainda pode se matricular ou
                    cancelar disciplinas, e a cobrança recebe cada alteração.
                </p>

                <div className="flex justify-end gap-2">
                    <Button variant="ghost" onClick={onClose}>
                        Voltar
                    </Button>
                    <Button
                        variant="dark"
                        loading={saving}
                        onClick={handleConfirm}
                    >
                        Confirmar matrícula
                    </Button>
                </div>
            </div>
        </Modal>
    );
}
