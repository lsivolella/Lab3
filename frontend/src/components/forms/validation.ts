// Client checks shared by the forms. They mirror the Bean Validation rules of
// the backend, which checks everything again.

/** The message when the value is blank, otherwise undefined. */
export function required(value: string, message: string): string | undefined {
    return value.trim() ? undefined : message;
}

export function isPositiveInteger(value: string): boolean {
    return /^\d+$/.test(value.trim()) && Number(value) > 0;
}

export function isEmail(value: string): boolean {
    return /^\S+@\S+\.\S+$/.test(value.trim());
}

/**
 * Checks the initial password: required to create an account, optional on
 * update (blank keeps the current one).
 */
export function checkPassword(
    value: string,
    creating: boolean,
): string | undefined {
    if (!value) {
        return creating ? 'Informe a senha inicial.' : undefined;
    }

    return value.length < 8 || value.length > 72
        ? 'A senha deve ter entre 8 e 72 caracteres.'
        : undefined;
}

export function checkEmail(value: string): string | undefined {
    if (!value.trim()) {
        return 'Informe o e-mail.';
    }

    return isEmail(value) ? undefined : 'E-mail inválido.';
}
