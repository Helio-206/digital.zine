import { apiFetch } from './http'
import { adaptEdition, adaptEditionPage, adaptArticle, adaptArticlesList } from './adapters'
import type { Edition, Article } from '../types'

interface ListParams {
  magazineId?: number
  free?: boolean
  year?: number
  page?: number
  size?: number
  sort?: string
}

export async function list(params: ListParams = {}): Promise<{ data: Edition[]; meta: { total: number; limit: number; offset: number } }> {
  const { magazineId, free, year, page = 0, size = 20, sort } = params
  const query = new URLSearchParams()
  query.set('pageable.page', String(page))
  query.set('pageable.size', String(size))
  if (magazineId != null) query.set('magazineId', String(magazineId))
  if (free != null) query.set('free', String(free))
  if (year != null) query.set('year', String(year))
  if (sort) query.set('pageable.sort', sort)
  const raw = await apiFetch(`/editions?${query.toString()}`)
  return adaptEditionPage(raw as Record<string, unknown>)
}

export async function getById(id: number): Promise<Edition | null> {
  const raw = await apiFetch(`/editions/${id}`)
  return adaptEdition(raw as Record<string, unknown>)
}

export async function create(body: Record<string, unknown>): Promise<Edition | null> {
  const raw = await apiFetch('/editions', { method: 'POST', body })
  return adaptEdition(raw as Record<string, unknown>)
}

export async function update(id: number, body: Record<string, unknown>): Promise<Edition | null> {
  const raw = await apiFetch(`/editions/${id}`, { method: 'PUT', body })
  return adaptEdition(raw as Record<string, unknown>)
}

export async function remove(id: number): Promise<void> {
  return apiFetch(`/editions/${id}`, { method: 'DELETE' })
}

export async function listArticles(editionId: number): Promise<Article[]> {
  const raw = await apiFetch(`/editions/${editionId}/articles`)
  return adaptArticlesList(raw as Record<string, unknown>[])
}

export async function createArticle(editionId: number, body: Record<string, unknown>): Promise<Article | null> {
  const raw = await apiFetch(`/editions/${editionId}/articles`, { method: 'POST', body })
  return adaptArticle(raw as Record<string, unknown>)
}

export async function updateArticle(editionId: number, articleId: number, body: Record<string, unknown>): Promise<Article | null> {
  const raw = await apiFetch(`/editions/${editionId}/articles/${articleId}`, { method: 'PUT', body })
  return adaptArticle(raw as Record<string, unknown>)
}

export async function deleteArticle(editionId: number, articleId: number): Promise<void> {
  return apiFetch(`/editions/${editionId}/articles/${articleId}`, { method: 'DELETE' })
}

export async function listTags(editionId: number): Promise<string[]> {
  const raw = await apiFetch(`/editions/${editionId}/tags`) as { tags?: string[] }
  return raw?.tags || []
}

export async function addTag(editionId: number, tag: string): Promise<string[]> {
  const raw = await apiFetch(`/editions/${editionId}/tags`, { method: 'POST', body: { tag } }) as { tags?: string[] }
  return raw?.tags || []
}

export async function removeTag(editionId: number, tag: string): Promise<void> {
  return apiFetch(`/editions/${editionId}/tags/${encodeURIComponent(tag)}`, { method: 'DELETE' })
}
