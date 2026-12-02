import { ChangePasswordForm } from '../components/ChangePasswordForm';
import { FormSection } from '../components/FormSection';
import { TextField } from '../components/ui/TextField';
import { useAuth } from '../hooks/useAuth';
import { ROLE_LABEL } from '../types/user';

/**
 * Account page of every profile: the account data (kept by the secretary, so
 * read-only here) and the password change.
 */
export function ProfilePage() {
    const { user } = useAuth();

    if (!user) {
        return null;
    }

    return (
        <section className="mx-auto max-w-3xl space-y-6">
            <h1 className="text-3xl font-bold tracking-tight">
                {user.role === 'SECRETARY' ? 'Minha conta' : 'Meu perfil'}
                <span className="text-brand-400">.</span>
            </h1>

            <FormSection
                title="Dados da conta"
                description="Para corrigir nome ou e-mail, procure a secretaria."
            >
                <TextField
                    className="sm:col-span-4"
                    label="Nome"
                    value={user.name}
                    readOnly
                />
                <TextField
                    className="sm:col-span-2"
                    label="Perfil"
                    value={ROLE_LABEL[user.role]}
                    readOnly
                />
                <TextField
                    className="sm:col-span-6"
                    label="E-mail"
                    value={user.email}
                    readOnly
                />
            </FormSection>

            <ChangePasswordForm />
        </section>
    );
}
