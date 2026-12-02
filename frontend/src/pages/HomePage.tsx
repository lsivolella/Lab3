import {
    BookOpen,
    CalendarRange,
    ClipboardList,
    Library,
    Receipt,
    Users,
    type LucideIcon,
} from 'lucide-react';
import { useAuth } from '../hooks/useAuth';
import type { Role } from '../types/user';

interface Feature {
    icon: LucideIcon;
    title: string;
    text: string;
}

/** What each profile does in the system (see docs/historias-de-usuario.md). */
const FEATURES: Record<Role, Feature[]> = {
    SECRETARY: [
        {
            icon: Library,
            title: 'Cursos e disciplinas',
            text: 'Cadastre os cursos, suas disciplinas e os créditos de cada uma.',
        },
        {
            icon: Users,
            title: 'Professores e alunos',
            text: 'Crie as contas de acesso e mantenha os dados atualizados.',
        },
        {
            icon: CalendarRange,
            title: 'Semestres e matrículas',
            text: 'Monte o currículo do semestre e abra ou encerre o período de matrículas.',
        },
    ],
    STUDENT: [
        {
            icon: BookOpen,
            title: 'Disciplinas ofertadas',
            text: 'Veja as disciplinas do semestre e as vagas restantes.',
        },
        {
            icon: ClipboardList,
            title: 'Minha matrícula',
            text: 'Escolha até 4 disciplinas obrigatórias e 2 optativas.',
        },
        {
            icon: Receipt,
            title: 'Cobranças',
            text: 'Ao confirmar a matrícula, o sistema de cobranças é avisado.',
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
                    Estas são as funções do seu perfil. Elas ficam disponíveis
                    no menu à medida que o protótipo evolui.
                </p>
            </div>

            <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                {FEATURES[user.role].map(({ icon: Icon, title, text }) => (
                    <li
                        key={title}
                        className="rounded-3xl bg-white p-6 shadow-sm ring-1 ring-cream-200"
                    >
                        <span className="grid size-11 place-items-center rounded-2xl bg-ink-900 text-brand-400">
                            <Icon className="size-5" aria-hidden="true" />
                        </span>
                        <h2 className="mt-4 font-semibold">{title}</h2>
                        <p className="mt-1 text-sm text-ink-500">{text}</p>
                        <span className="mt-4 inline-block rounded-full bg-cream-100 px-3 py-1 text-xs font-medium text-ink-500">
                            Em breve
                        </span>
                    </li>
                ))}
            </ul>
        </section>
    );
}
