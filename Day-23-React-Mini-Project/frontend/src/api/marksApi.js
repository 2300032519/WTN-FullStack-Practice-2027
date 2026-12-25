import { request } from './client'

export const marksApi = {
  getAll: () => request('/marks'), //                                                 GET  /api/marks
  add: (entry) => request('/marks', { method: 'POST', body: entry }), //              POST /api/marks
  update: (id, marks) => request(`/marks/${id}`, { method: 'PUT', body: { marks } }), // PUT  /api/marks/{id}
}
