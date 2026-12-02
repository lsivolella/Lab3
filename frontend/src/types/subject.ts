// Mirrors the backend DTOs in com.lucas.matriculas.dto.subject.

export interface SubjectResponse {
    id: string;
    code: string;
    name: string;
    credits: number;
    price: number;
}

export interface SubjectRequest {
    code: string;
    name: string;
    credits: number;
    /** Decimal string with a dot, e.g. "450.50". */
    price: string;
}
