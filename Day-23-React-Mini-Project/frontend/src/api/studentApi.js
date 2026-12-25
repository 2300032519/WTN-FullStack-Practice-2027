import { request } from './client'

// The functions below mirror the REST endpoints of the Student Service (called through the gateway).
export const studentApi = {
  getAll: () => request('/students'), //                              GET    /api/students
  search: (text) => request(`/students/search?q=${encodeURIComponent(text)}`), // GET /api/students/search?q=...
  getById: (id) => request(`/students/${id}`), //                     GET    /api/students/{id}
  create: (student) => request('/students', { method: 'POST', body: student }), //          POST   /api/students
  update: (id, student) => request(`/students/${id}`, { method: 'PUT', body: student }), // PUT    /api/students/{id}
  getReport: (id) => request(`/marks/student/${id}/report`), //                          GET /api/marks/student/{id}/report (Marks Service)
  getCourses: (id) => request(`/students/${id}/courses`), //                              GET /api/students/{id}/courses (circuit breaker)
  remove: (id) => request(`/students/${id}`, { method: 'DELETE' }), //                       DELETE /api/students/{id}
}
