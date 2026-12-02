// The API answers in English; the interface is in Portuguese. These maps
// translate the messages the backend can send. Unknown messages fall back to
// a generic text, so a new backend message never shows up in English.

const MESSAGES: Record<string, string> = {
    // Auth and account
    'Invalid email or password.': 'E-mail ou senha incorretos.',
    'Current password is incorrect.': 'A senha atual está incorreta.',
    'User not found.': 'Usuário não encontrado.',
    'Email already registered.': 'Este e-mail já está cadastrado.',

    // Secretary records
    'Already registered.': 'Este registro já existe.',
    'Course not found.': 'Curso não encontrado.',
    'Course name already registered.': 'Já existe um curso com este nome.',
    'Course has students and cannot be deleted.':
        'O curso tem alunos vinculados e não pode ser excluído.',
    'Subject not found.': 'Disciplina não encontrada.',
    'Subject code already registered.':
        'Já existe uma disciplina com este código.',
    'Subject has been offered and cannot be deleted.':
        'A disciplina já foi ofertada em um semestre e não pode ser excluída.',
    'Professor not found.': 'Professor não encontrado.',
    'Professor teaches in a semester in progress and cannot be deleted.':
        'O professor leciona em um semestre em andamento e não pode ser excluído.',
    'Student not found.': 'Aluno não encontrado.',
    'Student account is deactivated.': 'A conta deste aluno está desativada.',
    'Student is registered in a semester in progress and cannot be deleted.':
        'O aluno está matriculado no semestre em andamento e não pode ser excluído.',
    'Registration number already registered.':
        'Este número de matrícula já está em uso.',

    // Semesters and curriculum
    'Semester not found.': 'Semestre não encontrado.',
    'Semester already registered.': 'Este semestre já está cadastrado.',
    'Offering not found.': 'Oferta não encontrada.',
    'Subject already offered in this semester.':
        'Esta disciplina já está no currículo do semestre.',
    'Curriculum can only change before the enrollment period opens.':
        'O currículo só pode mudar antes da abertura do período de matrículas.',
    'Curriculum has no offerings.':
        'Oferte ao menos uma disciplina antes de abrir o período de matrículas.',
    'Enrollment period was already opened.':
        'O período de matrículas deste semestre já foi aberto.',
    'Another semester already has its enrollment period open.':
        'Outro semestre já está com o período de matrículas aberto.',
    'End date must be after start date.':
        'A data de término deve ser posterior à de início.',

    // Student registration
    'No enrollment period has been opened yet.':
        'Nenhum período de matrículas foi aberto ainda.',
    'Enrollment period is not open.':
        'O período de matrículas não está aberto.',
    'Already enrolled in this subject.':
        'Você já está matriculado nesta disciplina.',
    'Mandatory enrollment limit reached.':
        'Você já tem 4 disciplinas obrigatórias.',
    'Elective enrollment limit reached.':
        'Você já tem 2 disciplinas optativas.',
    'Offering is full.': 'Esta disciplina está lotada.',
    'Enrollment not found.': 'Matrícula não encontrada.',
    'Registration already confirmed.': 'Sua matrícula já está confirmada.',
    'Registration has no active enrollments.':
        'Matricule-se em ao menos uma disciplina antes de confirmar.',
    'Registration changed at the same time. Try again.':
        'Sua matrícula foi alterada ao mesmo tempo em outra janela. Tente novamente.',

    // Validation (per field)
    'Offering is required.': 'Escolha a disciplina.',
    'Enrollment type is required.': 'Escolha o tipo da matrícula.',
    'Year is required.': 'Informe o ano.',
    'Year must be between 2000 and 2100.': 'Informe um ano entre 2000 e 2100.',
    'Term is required.': 'Escolha o semestre.',
    'Term must be 1 or 2.': 'O semestre deve ser 1 ou 2.',
    'Subject is required.': 'Escolha a disciplina.',
    'Professor is required.': 'Escolha o professor.',
    'Start date is required.': 'Informe a data de início.',
    'End date is required.': 'Informe a data de término.',
    'Name is required.': 'Informe o nome.',
    'Name must be at most 150 characters.':
        'O nome deve ter no máximo 150 caracteres.',
    'Email must be at most 254 characters.':
        'O e-mail deve ter no máximo 254 caracteres.',
    'Code is required.': 'Informe o código.',
    'Code must be at most 20 characters.':
        'O código deve ter no máximo 20 caracteres.',
    'Credits are required.': 'Informe os créditos.',
    'Credits must be greater than zero.':
        'Os créditos devem ser maiores que zero.',
    'Price is required.': 'Informe o valor.',
    'Price cannot be negative.': 'O valor não pode ser negativo.',
    'Price must have up to 8 digits and 2 decimals.':
        'O valor deve ter até 8 dígitos e 2 casas decimais.',
    'Registration number is required.': 'Informe o número de matrícula.',
    'Registration number must be at most 20 characters.':
        'A matrícula deve ter no máximo 20 caracteres.',
    'Course is required.': 'Escolha o curso.',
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
