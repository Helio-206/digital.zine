import { apiFetch } from './http'
import { adaptEdition, adaptEditionPage, adaptArticle, adaptArticlesList } from './adapters'

export async function list({ magazineId, free, year, page = 0, size = 20, sort } = {}) {
  const params = new URLSearchParams()
  params.set('pageable.page', String(page))
  params.set('pageable.size', String(size))
  if (magazineId != null) params.set('magazineId', String(magazineId))
  if (free != null) params.set('free', String(free))
  if (year != null) params.set('year', String(year))
  if (sort) params.set('pageable.sort', sort)
  const raw = await apiFetch(`/editions?${params.toString()}`)
  return adaptEditionPage(raw)
}

export async function getById(id) {
  const raw = await apiFetch(`/editions/${id}`)
  return adaptEdition(raw)
}

export async function create(body) {
  const raw = await apiFetch('/editions', { method: 'POST', body })
  return adaptEdition(raw)
}

export async function update(id, body) {
  const raw = await apiFetch(`/editions/${id}`, { method: 'PUT', body })
  return adaptEdition(raw)
}

export async function remove(id) {
  return apiFetch(`/editions/${id}`, { method: 'DELETE' })
}

export async function listArticles(editionId) {
  const raw = await apiFetch(`/editions/${editionId}/articles`)
  return adaptArticlesList(raw)
}

export async function createArticle(editionId, body) {
  const raw = await apiFetch(`/editions/${editionId}/articles`, { method: 'POST', body })
  return adaptArticle(raw)
}

export async function updateArticle(editionId, articleId, body) {
  const raw = await apiFetch(`/editions/${editionId}/articles/${articleId}`, { method: 'PUT', body })
  return adaptArticle(raw)
}

export async function deleteArticle(editionId, articleId) {
  return apiFetch(`/editions/${editionId}/articles/${articleId}`, { method: 'DELETE' })
}

export async function listTags(editionId) {
  const raw = await apiFetch(`/editions/${editionId}/tags`)
  return raw?.tags || []
}

export async function addTag(editionId, tag) {
  const raw = await apiFetch(`/editions/${editionId}/tags`, { method: 'POST', body: { tag } })
  return raw?.tags || []
}

export async function removeTag(editionId, tag) {
  return apiFetch(`/editions/${editionId}/tags/${encodeURIComponent(tag)}`, { method: 'DELETE' })
}
