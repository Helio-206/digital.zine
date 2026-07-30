import { apiFetch } from './http'

export async function getMe(): Promise<Record<string, unknown>> {
  return apiFetch('/users/me') as Promise<Record<string, unknown>>
}

export async function updateMe(body: Record<string, unknown>): Promise<Record<string, unknown>> {
  return apiFetch('/users/me', { method: 'PUT', body }) as Promise<Record<string, unknown>>
}

export async function deleteMe(): Promise<void> {
  return apiFetch('/users/me', { method: 'DELETE' })
}

export async function changePassword(oldPassword: string, newPassword: string): Promise<Record<string, unknown>> {
  return apiFetch('/users/me/password', {
    method: 'PATCH',
    body: { oldPassword, newPassword },
  }) as Promise<Record<string, unknown>>
}
