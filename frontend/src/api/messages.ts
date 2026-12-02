// The API answers in English; the interface is in Portuguese. These maps
// translate the messages the backend can send. Unknown messages fall back to
// a generic text, so a new backend message never shows up in English.

const MESSAGES: Record<string, string> = {
    // Auth and account
    'Invalid email or password.': 'E-mail ou senha incorretos.',
    'Current password is incorrect.': 'A senha atual está incorreta.',
    'User not found.': 'Usuário não encontrado.',
    'Email already registered.': 'Este e-mail já está cadastrado.',

    // Validation (per field)
    'Email is required.': 'Informe o e-mail.',
    'Invalid email.': 'E-mail inválido.',
    'Password is required.': 'Informe a senha.',
    'Current password is required.': 'Informe a senha atual.',
    'New password is required.': 'Informe a nova senha.',
    'Password must be between 8 and 72 characters.':
        'A senha deve ter entre 8 e 72 caracteres.',
};

const GENERIC = 'Não foi possível concluir a operação. Tente novamente.';

export function translate(message: string | undefined): string {
    return (message && MESSAGES[message]) ?? GENERIC;
}

/** Translates the per-field validation errors of an ApiError. */
export function translateErrors(
    errors: Record<string, string>,
): Record<string, string> {
    return Object.fromEntries(
        Object.entries(errors).map(([field, message]) => [
            field,
            translate(message),
        ]),
    );
}
