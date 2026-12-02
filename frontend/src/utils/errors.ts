import { ApiError } from '../api/client';
import { translate, translateErrors } from '../api/messages';

export interface FormFailure {
    /** Message for the alert at the top of the form, or null. */
    message: string;
    /** Per-field messages, already in Portuguese. */
    errors: Record<string, string>;
}

/**
 * Turns an error of a form submission into what the form shows: the field
 * messages and one general message.
 */
export function toFormFailure(caught: unknown): FormFailure {
    if (!(caught instanceof ApiError)) {
        return {
            message: 'Não foi possível conectar ao servidor.',
            errors: {},
        };
    }

    const errors = translateErrors(caught.errors);

    return {
        message:
            Object.keys(errors).length > 0
                ? 'Revise os campos destacados.'
                : translate(caught.message),
        errors,
    };
}

/** Message of an action without a form, e.g. a delete. */
export function toMessage(caught: unknown): string {
    return caught instanceof ApiError
        ? translate(caught.message)
        : 'Não foi possível conectar ao servidor.';
}
