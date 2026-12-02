import type { CourseRequest, CourseResponse } from '../types/course';
import { crud } from './client';

export const coursesApi = crud<CourseResponse, CourseRequest>('courses');
