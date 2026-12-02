import { useCallback, useEffect, useState } from 'react';
import { toMessage } from '../utils/errors';

interface ResourceState<T> {
    /** Null while loading. */
    data: T | null;
    /** The API's message in Portuguese, e.g. why there is nothing to show. */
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
        } catch (caught) {
            setError(toMessage(caught));
        }
    }, [load]);

    useEffect(() => {
        // eslint-disable-next-line react-hooks/set-state-in-effect -- loads data from the API
        void reload();
    }, [reload]);

    return { data, error, reload };
}
