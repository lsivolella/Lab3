import { useCallback, useEffect, useState } from 'react';

interface ListState<T> {
    items: T[] | null;
    error: string | null;
    /** Loads the list again, e.g. after a create, update or delete. */
    reload: () => Promise<void>;
}

/** Loads a list from the API when the page opens. */
export function useList<T>(load: () => Promise<T[]>): ListState<T> {
    const [items, setItems] = useState<T[] | null>(null);
    const [error, setError] = useState<string | null>(null);

    const reload = useCallback(async () => {
        try {
            setItems(await load());
            setError(null);
        } catch {
            setError('Não foi possível carregar a lista.');
        }
    }, [load]);

    useEffect(() => {
        // eslint-disable-next-line react-hooks/set-state-in-effect -- loads data from the API
        void reload();
    }, [reload]);

    return { items, error, reload };
}
