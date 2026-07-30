import { getToken, clearSession } from './session'

const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1'

// Mirrors the backend's standard error body: { timestamp, status, error, message, path }.
export class ApiError extends Error {
  constructor({ status, error, message, path } = {}) {
    super(message || error || `Erro ${status ?? ''}`.trim())
    this.name = 'ApiError'
    this.status = status
    this.error = error
    this.path = path
  }
}

/**
 * Thin fetch wrapper: resolves the base URL, attaches the Bearer token (unless
 * `auth: false`), serializes/parses JSON, and throws ApiError on non-2xx.
 * A 401 on an authenticated call clears the session (token expired or
 * revoked) so the app can react (see AuthContext's session-cleared listener).
 */
export async function apiFetch(path, { method = 'GET', body, auth = true, headers = {} } = {}) {
  const isFormData = typeof FormData !== 'undefined' && body instanceof FormData
  const finalHeaders = { ...headers }
  if (!isFormData && body !== undefined) {
    finalHeaders['Content-Type'] = 'application/json'
  }
  if (auth) {
    const token = getToken()
    if (token) finalHeaders['Authorization'] = `Bearer ${token}`
  }

  const response = await fetch(`${BASE_URL}${path}`, {
    method,
    headers: finalHeaders,
    body: body === undefined ? undefined : isFormData ? body : JSON.stringify(body),
  })

  if (response.status === 204) return null

  const text = await response.text()
  const data = text ? JSON.parse(text) : null

  if (!response.ok) {
    if (response.status === 401 && auth) clearSession()
    throw new ApiError(data ?? { status: response.status })
  }
  return data
}
