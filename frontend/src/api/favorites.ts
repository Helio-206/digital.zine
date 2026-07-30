import { apiFetch } from './http'
import { adaptEditionPage } from './adapters'
import type { Edition } from '../types'

interface ListParams {
  page?: number
  size?: number
}

export async function list(params: ListParams = {}): Promise<{ data: Edition[]; meta: { total: number; limit: number; offset: number } }> {
  const { page = 0, size = 20 } = params
  const query = new URLSearchParams()
  query.set('pageable.page', String(page))
  query.set('pageable.size', String(size))
  const raw = await apiFetch(`/users/me/favorites?${query.toString()}`)
  return adaptEditionPage(raw as Record<string, unknown>)
}

export async function add(editionId: number): Promise<Record<string, unknown>> {
  return apiFetch(`/users/me/favorites/${editionId}`, { method: 'POST' }) as Promise<Record<string, unknown>>
}

export async function remove(editionId: number): Promise<void> {
  return apiFetch(`/users/me/favorites/${editionId}`, { method: 'DELETE' })
}
