import type { ReactNode } from 'react';

interface PageHeaderProps {
    title: string;
    description?: string;
    /** Main action of the page, e.g. a "Novo" button. */
    action?: ReactNode;
}

export function PageHeader({ title, description, action }: PageHeaderProps) {
    return (
        <div className="flex flex-wrap items-end justify-between gap-4">
            <div>
                <h1 className="text-3xl font-bold tracking-tight">
                    {title}
                    <span className="text-brand-400">.</span>
                </h1>
                {description && (
                    <p className="mt-2 text-sm text-ink-500">{description}</p>
                )}
            </div>
            {action}
        </div>
    );
}
