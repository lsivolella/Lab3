import { useCallback, useEffect, useState } from 'react';

interface ResourceState<T> {
    /** Null while loading. */
    data: T | null;
    error: string | null;
    /** Loads the data again, e.g. after a change. */
    reload: () => Promise<void>;
}

/**
 * Loads data from the API when the page opens. The load function must be
 * stable (module function or useCallback), or it loads on every render.
 */
export function useResource<T>(load: () => Promise<T>): ResourceState<T> {
    const [data, setData] = useState<T | null>(null);
    const [error, setError] = useState<string | null>(null);

    const reload = useCallback(async () => {
        try {
            setData(await load());
            setError(null);
        } catch {
            setError('Não foi possível carregar os dados.');
        }
    }, [load]);

    useEffect(() => {
        // eslint-disable-next-line react-hooks/set-state-in-effect -- loads data from the API
        void reload();
    }, [reload]);

    return { data, error, reload };
}
