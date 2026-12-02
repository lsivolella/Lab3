import { useResource } from './useResource';

interface ListState<T> {
    /** Null while loading. */
    items: T[] | null;
    error: string | null;
    /** Loads the list again, e.g. after a create, update or delete. */
    reload: () => Promise<void>;
}

/** Loads a list from the API when the page opens. */
export function useList<T>(load: () => Promise<T[]>): ListState<T> {
    const { data, error, reload } = useResource(load);

    return {
        items: data,
        error: error && 'Não foi possível carregar a lista.',
        reload,
    };
}
