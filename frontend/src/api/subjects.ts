import type { SubjectRequest, SubjectResponse } from '../types/subject';
import { crud } from './client';

export const subjectsApi = crud<SubjectResponse, SubjectRequest>('subjects');
