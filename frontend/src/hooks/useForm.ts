import { useState } from 'react';
import { toFormFailure } from '../utils/errors';

type Errors = Record<string, string | undefined>;

/**
 * State of a create or edit form: the values, the field errors (from the
 * client checks or the API) and the submission.
 */
export function useForm<T extends object>(initial: T) {
    const [values, setValues] = useState<T>(initial);
    const [errors, setErrors] = useState<Errors>({});
    const [error, setError] = useState<string | null>(null);
    const [saving, setSaving] = useState(false);

    function set<K extends keyof T>(field: K, value: T[K]) {
        setValues((current) => ({ ...current, [field]: value }));
        setErrors((current) => ({ ...current, [field]: undefined }));
    }

    /**
     * Runs the client checks, then the request. Returns true when saved; on
     * failure shows the API messages on the fields and in the alert.
     */
    async function submit(
        validate: (values: T) => Errors,
        send: (values: T) => Promise<unknown>,
    ): Promise<boolean> {
        setError(null);

        const clientErrors = Object.fromEntries(
            Object.entries(validate(values)).filter(([, message]) => message),
        );
        setErrors(clientErrors);

        if (Object.keys(clientErrors).length > 0) {
            setError('Revise os campos destacados.');
            return false;
        }

        setSaving(true);

        try {
            await send(values);
            return true;
        } catch (caught) {
            const failure = toFormFailure(caught);
            setErrors(failure.errors);
            setError(failure.message);
            return false;
        } finally {
            setSaving(false);
        }
    }

    return { values, errors, error, saving, set, submit };
}
