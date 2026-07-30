import { apiFetch } from './http'
import { adaptEditionPage, adaptFavoriteResponse } from './adapters'

export async function list({ page = 0, size = 20 } = {}) {
  const params = new URLSearchParams()
  params.set('pageable.page', String(page))
  params.set('pageable.size', String(size))
  const raw = await apiFetch(`/users/me/favorites?${params.toString()}`)
  return adaptEditionPage(raw)
}

export async function add(editionId) {
  const raw = await apiFetch(`/users/me/favorites/${editionId}`, { method: 'POST' })
  return adaptFavoriteResponse(raw)
}

export async function remove(editionId) {
  return apiFetch(`/users/me/favorites/${editionId}`, { method: 'DELETE' })
}
