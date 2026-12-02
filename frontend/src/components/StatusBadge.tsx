import type { Tone } from '../utils/labels';

const TONES: Record<Tone, string> = {
    neutral: 'bg-cream-100 text-ink-500',
    brand: 'bg-brand-300/30 text-brand-600',
    success: 'bg-emerald-50 text-emerald-700',
    warning: 'bg-orange-50 text-orange-700',
    danger: 'bg-red-50 text-red-700',
};

/** Small colored pill with a status, e.g. "Matrículas abertas". */
export function StatusBadge({ label, tone }: { label: string; tone: Tone }) {
    return (
        <span
            className={`inline-block rounded-full px-2.5 py-1 text-xs font-medium whitespace-nowrap ${TONES[tone]}`}
        >
            {label}
        </span>
    );
}
