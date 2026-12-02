// Display formats used across the app (Brazilian Portuguese).

export function onlyDigits(value: string): string {
    return value.replace(/\D/g, '');
}

const money = new Intl.NumberFormat('pt-BR', {
    style: 'currency',
    currency: 'BRL',
});

/** 4500.5 -> "R$ 4.500,50" */
export function formatMoney(value: number): string {
    return money.format(value);
}

/** "2027-01-10" -> "10/01/2027" (ISO date from the API, no time zone shift). */
export function formatDate(isoDate: string): string {
    const [year, month, day] = isoDate.split('-');
    return `${day}/${month}/${year}`;
}

const dateTime = new Intl.DateTimeFormat('pt-BR', {
    dateStyle: 'short',
    timeStyle: 'short',
});

/** Instant from the API -> "10/01/2027, 14:30" in the local time zone. */
export function formatDateTime(instant: string): string {
    return dateTime.format(new Date(instant));
}

/** "10/01/2027 a 24/01/2027", or null before the dates are set. */
export function formatPeriod(period: {
    enrollmentStart: string | null;
    enrollmentEnd: string | null;
}): string | null {
    return period.enrollmentStart && period.enrollmentEnd
        ? `${formatDate(period.enrollmentStart)} a ${formatDate(period.enrollmentEnd)}`
        : null;
}

/** Today as an ISO date (yyyy-mm-dd) in the local time zone. */
export function todayIso(): string {
    const now = new Date();
    const month = String(now.getMonth() + 1).padStart(2, '0');
    const day = String(now.getDate()).padStart(2, '0');
    return `${now.getFullYear()}-${month}-${day}`;
}
