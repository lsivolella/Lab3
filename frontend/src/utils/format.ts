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
