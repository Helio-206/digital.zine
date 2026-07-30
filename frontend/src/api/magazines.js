import { apiFetch } from './http'

export async function list() {
  return apiFetch('/magazines')
}

export async function getById(id) {
  return apiFetch(`/magazines/${id}`)
}

export async function create(name) {
  return apiFetch('/magazines', { method: 'POST', body: { name } })
}

export async function update(id, name) {
  return apiFetch(`/magazines/${id}`, { method: 'PUT', body: { name } })
}

export async function remove(id) {
  return apiFetch(`/magazines/${id}`, { method: 'DELETE' })
}
