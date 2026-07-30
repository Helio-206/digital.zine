import { apiFetch } from './http'

export function login(email, password) {
  return apiFetch('/auth/login', { method: 'POST', auth: false, body: { email, password } })
}

export function register({ firstName, lastName, email, password, dateOfBirth }) {
  return apiFetch('/auth/register', {
    method: 'POST',
    auth: false,
    body: { firstName, lastName, email, password, dateOfBirth },
  })
}

export function refresh() {
  return apiFetch('/auth/refresh', { method: 'POST' })
}
