import { Info } from 'lucide-react';
import type { ReactNode } from 'react';

/** Neutral message in place of a page's content, e.g. "nothing here yet". */
export function Notice({ children }: { children: ReactNode }) {
    return (
        <div className="flex items-start gap-3 rounded-3xl bg-white p-6 text-sm text-ink-500 shadow-sm ring-1 ring-cream-200">
            <Info className="mt-0.5 size-4 shrink-0" aria-hidden="true" />
            <span>{children}</span>
        </div>
    );
}
