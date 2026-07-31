import type { Edition, Article, FlipbookData, FlipbookPage } from '../types'
import { resolveApiUrl } from './http'

const MONTHS = [
  'Janeiro', 'Fevereiro', 'Março', 'Abril', 'Maio', 'Junho',
  'Julho', 'Agosto', 'Setembro', 'Outubro', 'Novembro', 'Dezembro',
]

export function formatPrice(price: number | null | undefined): string | null {
  if (price == null) return null
  const formatted = Number(price).toLocaleString('pt-AO')
  return `AKZ ${formatted}`
}

export function formatDateLabel(isoStr: string | null | undefined): string | null {
  if (!isoStr) return null
  const d = new Date(isoStr + 'T00:00:00')
  return `${MONTHS[d.getMonth()]} ${d.getFullYear()}`
}

export function adaptEdition(backendEdition: Record<string, unknown> | null | undefined): Edition | null {
  if (!backendEdition) return null
  const rawCover = backendEdition.coverUrl as string
  return {
    id: backendEdition.id as number,
    vol: backendEdition.number as number,
    title: backendEdition.theme as string,
    subtitle: (backendEdition.tagline as string) || '',
    description: (backendEdition.description as string) || '',
    cover: rawCover ? resolveApiUrl(rawCover) : '/images/placeholder.png',
    date: formatDateLabel(backendEdition.releaseDate as string),
    dateIso: backendEdition.releaseDate as string,
    pages: (backendEdition.pageCount as number) || 0,
    price: formatPrice(backendEdition.price as number),
    isFree: !!(backendEdition.free as boolean),
    published: !!(backendEdition.published as boolean),
    magazineId: backendEdition.magazineId as number,
    magazineName: backendEdition.magazineName as string,
    tags: (backendEdition.tags as string[]) || [],
  }
}

export function adaptEditionPage(backendPage: Record<string, unknown> | null | undefined): { data: Edition[]; meta: { total: number; limit: number; offset: number } } {
  if (!backendPage) return { data: [], meta: { total: 0, limit: 20, offset: 0 } }
  const content = ((backendPage.content || []) as Record<string, unknown>[]).map(adaptEdition).filter((e): e is Edition => e !== null)
  const page = backendPage.page as Record<string, unknown> | undefined
  return {
    data: content,
    meta: {
      total: (page?.totalElements as number) ?? (backendPage.totalElements as number) ?? 0,
      limit: (page?.size as number) ?? (backendPage.size as number) ?? 20,
      offset: (page?.number as number) ?? (backendPage.number as number) ?? 0,
    },
  }
}

export function adaptArticle(backendArticle: Record<string, unknown> | null | undefined): Article | null {
  if (!backendArticle) return null
  return {
    id: backendArticle.id as number,
    title: backendArticle.title as string,
    desc: (backendArticle.description as string) || '',
    page: backendArticle.page as number,
    order: backendArticle.order as number,
  }
}

export function adaptArticlesList(backendArticles: Record<string, unknown>[] | null | undefined): Article[] {
  return ((backendArticles || []) as Record<string, unknown>[]).map(a => adaptArticle(a)).filter((a): a is Article => a !== null)
}

export function adaptFlipbookResponse(backendFlipbook: Record<string, unknown> | null | undefined): FlipbookData | null {
  if (!backendFlipbook) return null
  return {
    processingState: backendFlipbook.processingState as string,
    generatedAt: backendFlipbook.generatedAt as string,
    pages: ((backendFlipbook.pages || []) as Record<string, unknown>[]).map((p: Record<string, unknown>) => ({
      order: p.order as number,
      type: ((p.type as string)?.toLowerCase() === 'capa' ? 'cover' : 'content') as FlipbookPage['type'],
    })),
  }
}
