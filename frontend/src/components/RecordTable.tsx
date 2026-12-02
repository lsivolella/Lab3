import { Pencil, Trash2 } from 'lucide-react';
import type { ReactNode } from 'react';
import { Alert } from './ui/Alert';

export interface Column<T> {
    header: string;
    cell: (item: T) => ReactNode;
    /** Extra classes of the cells, e.g. to hide a column on phones. */
    className?: string;
}

interface RecordTableProps<T extends { id: string }> {
    /** Null while loading. */
    items: T[] | null;
    error: string | null;
    columns: Column<T>[];
    /** Text when the list is empty. */
    empty: string;
    onEdit?: (item: T) => void;
    onDelete?: (item: T) => void;
    /** Rows without actions, e.g. deactivated accounts. */
    readOnly?: (item: T) => boolean;
    /** Text of the delete button, e.g. "Cancelar matrícula". */
    deleteLabel?: string;
}

/** List of a secretary record, with edit and delete buttons on each row. */
export function RecordTable<T extends { id: string }>({
    items,
    error,
    columns,
    empty,
    onEdit,
    onDelete,
    readOnly,
    deleteLabel = 'Excluir',
}: RecordTableProps<T>) {
    const hasActions = Boolean(onEdit ?? onDelete);

    if (error) {
        return <Alert>{error}</Alert>;
    }

    if (!items) {
        return <div className="h-64 animate-pulse rounded-3xl bg-white/60" />;
    }

    if (items.length === 0) {
        return (
            <p className="rounded-3xl bg-white p-10 text-center text-sm text-ink-500 shadow-sm ring-1 ring-cream-200">
                {empty}
            </p>
        );
    }

    return (
        <div className="overflow-x-auto rounded-3xl bg-white shadow-sm ring-1 ring-cream-200">
            <table className="w-full text-left text-sm">
                <thead className="border-b border-cream-200 text-xs tracking-wide text-ink-500 uppercase">
                    <tr>
                        {columns.map((column) => (
                            <th
                                key={column.header}
                                scope="col"
                                className={`px-4 py-4 font-medium sm:px-6 ${column.className ?? ''}`}
                            >
                                {column.header}
                            </th>
                        ))}
                        {hasActions && (
                            <th scope="col" className="px-4 py-4 sm:px-6">
                                <span className="sr-only">Ações</span>
                            </th>
                        )}
                    </tr>
                </thead>
                <tbody className="divide-y divide-cream-100">
                    {items.map((item) => (
                        <tr key={item.id} className="hover:bg-cream-50">
                            {columns.map((column) => (
                                <td
                                    key={column.header}
                                    className={`px-4 py-4 sm:px-6 ${column.className ?? ''}`}
                                >
                                    {column.cell(item)}
                                </td>
                            ))}
                            {hasActions && (
                                <td className="px-4 py-3 sm:px-6">
                                    {!readOnly?.(item) && (
                                        <div className="flex justify-end gap-1">
                                            {onEdit && (
                                                <button
                                                    type="button"
                                                    title="Editar"
                                                    onClick={() => onEdit(item)}
                                                    className="grid size-9 place-items-center rounded-xl text-ink-500 transition-colors hover:bg-cream-100 hover:text-ink-900"
                                                >
                                                    <Pencil
                                                        className="size-4"
                                                        aria-hidden="true"
                                                    />
                                                    <span className="sr-only">
                                                        Editar
                                                    </span>
                                                </button>
                                            )}
                                            {onDelete && (
                                                <button
                                                    type="button"
                                                    title={deleteLabel}
                                                    onClick={() =>
                                                        onDelete(item)
                                                    }
                                                    className="grid size-9 place-items-center rounded-xl text-ink-500 transition-colors hover:bg-red-50 hover:text-red-600"
                                                >
                                                    <Trash2
                                                        className="size-4"
                                                        aria-hidden="true"
                                                    />
                                                    <span className="sr-only">
                                                        {deleteLabel}
                                                    </span>
                                                </button>
                                            )}
                                        </div>
                                    )}
                                </td>
                            )}
                        </tr>
                    ))}
                </tbody>
            </table>
        </div>
    );
}
