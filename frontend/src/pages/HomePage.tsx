import {
    ArrowRight,
    BookOpen,
    CalendarRange,
    ClipboardList,
    Library,
    Presentation,
    Receipt,
    Users,
    type LucideIcon,
} from 'lucide-react';
import { Link } from 'react-router';
import { useAuth } from '../hooks/useAuth';
import type { Role } from '../types/user';

interface Feature {
    icon: LucideIcon;
    title: string;
    text: string;
    /** Page of the feature; without it the card says "Em breve". */
    to?: string;
}

/** What each profile does in the system (see docs/historias-de-usuario.md). */
const FEATURES: Record<Role, Feature[]> = {
    SECRETARY: [
        {
            icon: Library,
            title: 'Cursos',
            text: 'Cadastre os cursos e as disciplinas que compõem cada um.',
            to: '/cursos',
        },
        {
            icon: BookOpen,
            title: 'Disciplinas',
            text: 'Código, créditos e o valor cobrado de cada disciplina.',
            to: '/disciplinas',
        },
        {
            icon: Presentation,
            title: 'Professores',
            text: 'Crie as contas dos professores com uma senha inicial.',
            to: '/professores',
        },
        {
            icon: Users,
            title: 'Alunos',
            text: 'Crie as contas dos alunos e vincule cada um a um curso.',
            to: '/alunos',
        },
        {
            icon: CalendarRange,
            title: 'Semestres e matrículas',
            text: 'Monte o currículo do semestre e abra ou encerre o período de matrículas.',
            to: '/semestres',
        },
    ],
    STUDENT: [
        {
            icon: BookOpen,
            title: 'Disciplinas ofertadas',
            text: 'Veja as disciplinas do semestre e as vagas restantes.',
            to: '/ofertas',
        },
        {
            icon: ClipboardList,
            title: 'Minha matrícula',
            text: 'Escolha até 4 disciplinas obrigatórias e 2 optativas.',
            to: '/minha-matricula',
        },
        {
            icon: Receipt,
            title: 'Cobranças',
            text: 'Ao confirmar a matrícula, o sistema de cobranças é avisado.',
            to: '/minha-matricula',
        },
    ],
    PROFESSOR: [
        {
            icon: BookOpen,
            title: 'Minhas disciplinas',
            text: 'Veja as disciplinas que você leciona em cada semestre.',
        },
        {
            icon: Users,
            title: 'Alunos matriculados',
            text: 'Consulte a lista de alunos de cada turma.',
        },
    ],
};

/** First page after the login, with what the profile of the user can do. */
export function HomePage() {
    const { user } = useAuth();

    if (!user) {
        return null;
    }

    const firstName = user.name.split(' ')[0];

    return (
        <section className="mx-auto max-w-5xl space-y-8">
            <div>
                <h1 className="text-3xl font-bold tracking-tight">
                    Olá, {firstName}
                    <span className="text-brand-400">.</span>
                </h1>
                <p className="mt-2 text-sm text-ink-500">
                    Estas são as funções do seu perfil. As marcadas como “Em
                    breve” chegam nas próximas versões do protótipo.
                </p>
            </div>

            <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                {FEATURES[user.role].map(({ icon: Icon, title, text, to }) => {
                    const content = (
                        <>
                            <span className="grid size-11 place-items-center rounded-2xl bg-ink-900 text-brand-400">
                                <Icon className="size-5" aria-hidden="true" />
                            </span>
                            <h2 className="mt-4 font-semibold">{title}</h2>
                            <p className="mt-1 text-sm text-ink-500">{text}</p>
                            {to ? (
                                <span className="mt-4 inline-flex items-center gap-1 text-sm font-semibold text-brand-600">
                                    Abrir
                                    <ArrowRight
                                        className="size-4 transition-transform group-hover:translate-x-0.5"
                                        aria-hidden="true"
                                    />
                                </span>
                            ) : (
                                <span className="mt-4 inline-block rounded-full bg-cream-100 px-3 py-1 text-xs font-medium text-ink-500">
                                    Em breve
                                </span>
                            )}
                        </>
                    );
                    const card =
                        'block h-full rounded-3xl bg-white p-6 shadow-sm ring-1 ring-cream-200';

                    return (
                        <li key={title}>
                            {to ? (
                                <Link
                                    to={to}
                                    className={`group ${card} transition-shadow hover:shadow-md hover:ring-brand-400`}
                                >
                                    {content}
                                </Link>
                            ) : (
                                <div className={card}>{content}</div>
                            )}
                        </li>
                    );
                })}
            </ul>
        </section>
    );
}
