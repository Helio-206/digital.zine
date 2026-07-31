import { apiFetch } from './http'
import { adaptFlipbookResponse } from './adapters'
import type { FlipbookData } from '../types'

export async function get(editionId: number): Promise<FlipbookData | null> {
  const raw = await apiFetch(`/editions/${editionId}/flipbook`)
  return adaptFlipbookResponse(raw as Record<string, unknown>)
}

export async function uploadPdf(editionId: number, pdfFile: File): Promise<Record<string, unknown>> {
  const formData = new FormData()
  formData.append('pdf', pdfFile)
  return apiFetch(`/editions/${editionId}/flipbook`, {
    method: 'POST',
    body: formData,
  }) as Promise<Record<string, unknown>>
}

export function getPageImageUrl(editionId: number, order: number): string {
  const base = import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1'
  return `${base}/editions/${editionId}/pages/${order}/image`
}

export async function updatePageType(editionId: number, order: number, type: string): Promise<Record<string, unknown>> {
  return apiFetch(`/editions/${editionId}/pages/${order}`, {
    method: 'PATCH',
    body: { type },
  }) as Promise<Record<string, unknown>>
}
