import { CalendarCheck } from 'lucide-react';
import type { ReactNode } from 'react';
import type { SemesterResponse } from '../types/semester';
import { formatPeriod } from '../utils/format';
import { SEMESTER_STATUS } from '../utils/labels';
import { StatusBadge } from './StatusBadge';

interface PeriodCardProps {
    semester: SemesterResponse;
    /** What the period means for the user right now. */
    hint: string;
    /** Button of the page, e.g. open or close the period. */
    action?: ReactNode;
}

/** The enrollment period of a semester: status, dates and a hint. */
export function PeriodCard({ semester, hint, action }: PeriodCardProps) {
    const period = formatPeriod(semester);

    return (
        <div className="flex flex-wrap items-center justify-between gap-4 rounded-3xl bg-white p-6 shadow-sm ring-1 ring-cream-200">
            <div className="flex items-start gap-4">
                <span className="grid size-11 shrink-0 place-items-center rounded-2xl bg-ink-900 text-brand-400">
                    <CalendarCheck className="size-5" aria-hidden="true" />
                </span>
                <div className="space-y-1">
                    <div className="flex flex-wrap items-center gap-2">
                        <h2 className="font-semibold">Período de matrículas</h2>
                        <StatusBadge {...SEMESTER_STATUS[semester.status]} />
                    </div>
                    {period && <p className="text-sm">{period}</p>}
                    <p className="text-sm text-ink-500">{hint}</p>
                </div>
            </div>
            {action}
        </div>
    );
}
