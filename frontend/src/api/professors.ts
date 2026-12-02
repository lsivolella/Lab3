import type { ProfessorRequest, ProfessorResponse } from '../types/professor';
import { crud } from './client';

export const professorsApi = crud<ProfessorResponse, ProfessorRequest>(
    'professors',
);
