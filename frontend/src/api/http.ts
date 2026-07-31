import { getToken, clearSession } from './session'

const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1'

export function resolveApiUrl(path: string): string {
  if (/^https?:\/\//i.test(path)) return path
  try {
    return `${new URL(BASE_URL).origin}${path}`
  } catch {
    return path
  }
}

export interface ApiErrorData {
  status: number
  error: string
  message: string
  path: string
}

export class ApiError extends Error {
  status: number
  error: string
  path: string

  constructor(data: Partial<ApiErrorData> = {}) {
    super(data.message || data.error || `Erro ${data.status ?? ''}`.trim())
    this.name = 'ApiError'
    this.status = data.status ?? 0
    this.error = data.error ?? ''
    this.path = data.path ?? ''
  }
}

interface FetchOptions {
  method?: string
  body?: unknown
  auth?: boolean
  headers?: Record<string, string>
}

export async function apiFetch(path: string, { method = 'GET', body, auth = true, headers = {} }: FetchOptions = {}) {
  const isFormData = typeof FormData !== 'undefined' && body instanceof FormData
  const finalHeaders: Record<string, string> = { ...headers }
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
    body: body === undefined ? undefined : isFormData ? (body as FormData) : JSON.stringify(body),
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
