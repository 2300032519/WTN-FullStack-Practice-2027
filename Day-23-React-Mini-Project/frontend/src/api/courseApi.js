import { request } from './client'

export const courseApi = {
  getAll: () => request('/courses'), //                                       GET  /api/courses
  create: (course) => request('/courses', { method: 'POST', body: course }), // POST /api/courses
}
