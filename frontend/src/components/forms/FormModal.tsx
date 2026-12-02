import type { FormEvent, ReactNode } from 'react';
import { Alert } from '../ui/Alert';
import { Button } from '../ui/Button';
import { Modal } from '../ui/Modal';

interface FormModalProps {
    title: string;
    error: string | null;
    saving: boolean;
    onSubmit: () => void;
    onClose: () => void;
    /** Text of the submit button. */
    submitLabel?: string;
    /** Fields on a 6-column grid (use sm:col-span-*). */
    children: ReactNode;
}

/** Dialog with a create or edit form, its error alert and the save buttons. */
export function FormModal({
    title,
    error,
    saving,
    onSubmit,
    onClose,
    submitLabel = 'Salvar',
    children,
}: FormModalProps) {
    function handleSubmit(event: FormEvent<HTMLFormElement>) {
        event.preventDefault();
        onSubmit();
    }

    return (
        <Modal title={title} onClose={onClose}>
            <form className="space-y-5" onSubmit={handleSubmit} noValidate>
                {error && <Alert>{error}</Alert>}
                <div className="grid gap-5 sm:grid-cols-6">{children}</div>
                <div className="flex justify-end gap-2">
                    <Button type="button" variant="ghost" onClick={onClose}>
                        Cancelar
                    </Button>
                    <Button type="submit" variant="dark" loading={saving}>
                        {submitLabel}
                    </Button>
                </div>
            </form>
        </Modal>
    );
}
