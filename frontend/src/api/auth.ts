import { apiFetch } from './http'

export function login(email: string, password: string) {
  return apiFetch('/auth/login', { method: 'POST', auth: false, body: { email, password } })
}

export function register(fields: Record<string, unknown>) {
  return apiFetch('/auth/register', {
    method: 'POST',
    auth: false,
    body: {
      firstName: fields.firstName as string,
      lastName: fields.lastName as string,
      email: fields.email as string,
      password: fields.password as string,
      dateOfBirth: fields.dateOfBirth as string,
    },
  })
}

export function refresh() {
  return apiFetch('/auth/refresh', { method: 'POST' })
}
