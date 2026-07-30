import { apiFetch } from './http'

export async function getMe() {
  return apiFetch('/users/me')
}

export async function updateMe(body) {
  return apiFetch('/users/me', { method: 'PUT', body })
}

export async function deleteMe() {
  return apiFetch('/users/me', { method: 'DELETE' })
}

export async function changePassword(oldPassword, newPassword) {
  return apiFetch('/users/me/password', {
    method: 'PATCH',
    body: { oldPassword, newPassword },
  })
}
