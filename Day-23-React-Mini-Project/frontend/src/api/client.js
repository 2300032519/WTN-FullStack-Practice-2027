// One place that talks to the backend. Every request goes through the API Gateway (port 8090).
export const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8090/api'

// An error that carries what the backend said: the HTTP status, a readable message and (for validation) the field errors.
export class ApiError extends Error {
  constructor(message, { status = 0, fieldErrors = null } = {}) {
    super(message)
    this.name = 'ApiError'
    this.status = status
    this.fieldErrors = fieldErrors
  }
}

export async function request(path, { method = 'GET', body } = {}) {
  let response
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      method,
      headers: body === undefined ? undefined : { 'Content-Type': 'application/json' },
      body: body === undefined ? undefined : JSON.stringify(body),
    })
  } catch {
    // fetch only REJECTS when the request could not be made at all (server down, no network, blocked by CORS)
    throw new ApiError('Cannot reach the server. Check that the API Gateway is running on port 8090.')
  }

  if (response.status === 204) return null // "No Content", for example after DELETE

  // Our Spring Boot services answer errors with JSON: { status, error, message, path, fieldErrors }
  const text = await response.text()
  let data = null
  try {
    data = text ? JSON.parse(text) : null
  } catch {
    // the answer was not JSON (for example an HTML error page)
  }

  // fetch does NOT reject on 404 or 500: we must check response.ok ourselves
  if (!response.ok) {
    throw new ApiError(data?.message || `The server answered with status ${response.status}`, {
      status: response.status,
      fieldErrors: data?.fieldErrors ?? null,
    })
  }
  return data
}
