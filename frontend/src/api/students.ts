import type { StudentRequest, StudentResponse } from '../types/student';
import { crud } from './client';

export const studentsApi = crud<StudentResponse, StudentRequest>('students');
