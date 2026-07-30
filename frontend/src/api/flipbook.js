import { apiFetch } from './http'
import { adaptFlipbookResponse } from './adapters'

export async function get(editionId) {
  const raw = await apiFetch(`/editions/${editionId}/flipbook`)
  return adaptFlipbookResponse(raw)
}

export async function uploadPdf(editionId, pdfFile) {
  const formData = new FormData()
  formData.append('pdf', pdfFile)
  return apiFetch(`/editions/${editionId}/flipbook`, {
    method: 'POST',
    body: formData,
  })
}

export async function getPageImageUrl(editionId, order) {
  const base = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1'
  return `${base}/editions/${editionId}/pages/${order}/image`
}

export async function updatePageType(editionId, order, type) {
  return apiFetch(`/editions/${editionId}/pages/${order}`, {
    method: 'PATCH',
    body: { type },
  })
}
