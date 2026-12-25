import { request } from './client'

export const departmentApi = {
  getAll: () => request('/departments'), // GET /api/departments
}
