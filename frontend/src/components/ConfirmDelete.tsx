import { useState, type ReactNode } from 'react';
import { toMessage } from '../utils/errors';
import { Alert } from './ui/Alert';
import { Button } from './ui/Button';
import { Modal } from './ui/Modal';

interface ConfirmDeleteProps {
    title: string;
    children: ReactNode;
    /** Calls the API; a rejection shows its message in the dialog. */
    onConfirm: () => Promise<void>;
    onClose: () => void;
    /** Text of the confirm button. */
    confirmLabel?: string;
    /** Text of the button that closes the dialog without acting. */
    dismissLabel?: string;
}

/** Asks before deleting a record and shows why the API refused it, if it did. */
export function ConfirmDelete({
    title,
    children,
    onConfirm,
    onClose,
    confirmLabel = 'Excluir',
    dismissLabel = 'Cancelar',
}: ConfirmDeleteProps) {
    const [deleting, setDeleting] = useState(false);
    const [error, setError] = useState<string | null>(null);

    async function handleConfirm() {
        setDeleting(true);
        setError(null);

        try {
            await onConfirm();
            onClose();
        } catch (caught) {
            setError(toMessage(caught));
            setDeleting(false);
        }
    }

    return (
        <Modal title={title} onClose={onClose}>
            <div className="space-y-5">
                {error && <Alert>{error}</Alert>}
                <div className="text-sm text-ink-700">{children}</div>
                <div className="flex justify-end gap-2">
                    <Button variant="ghost" onClick={onClose}>
                        {dismissLabel}
                    </Button>
                    <Button
                        variant="danger"
                        loading={deleting}
                        onClick={handleConfirm}
                    >
                        {confirmLabel}
                    </Button>
                </div>
            </div>
        </Modal>
    );
}
