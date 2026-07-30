const MONTHS = [
  'Janeiro', 'Fevereiro', 'Março', 'Abril', 'Maio', 'Junho',
  'Julho', 'Agosto', 'Setembro', 'Outubro', 'Novembro', 'Dezembro',
]

export function formatPrice(price) {
  if (price == null) return null
  const formatted = Number(price).toLocaleString('pt-AO')
  return `AKZ ${formatted}`
}

export function formatDateLabel(isoStr) {
  if (!isoStr) return null
  const d = new Date(isoStr + 'T00:00:00')
  return `${MONTHS[d.getMonth()]} ${d.getFullYear()}`
}

export function adaptEdition(backendEdition) {
  if (!backendEdition) return null
  return {
    id: backendEdition.id,
    vol: backendEdition.number,
    title: backendEdition.theme,
    subtitle: backendEdition.tagline || '',
    description: backendEdition.description || '',
    cover: backendEdition.coverUrl || '/images/placeholder.png',
    date: formatDateLabel(backendEdition.releaseDate),
    dateIso: backendEdition.releaseDate,
    pages: backendEdition.pageCount || 0,
    price: formatPrice(backendEdition.price),
    isFree: !!backendEdition.free,
    magazineId: backendEdition.magazineId,
    magazineName: backendEdition.magazineName,
    tags: backendEdition.tags || [],
    overview: backendEdition.description || '',
    status: 'published',
  }
}

export function adaptEditionPage(backendPage) {
  if (!backendPage) return { data: [], meta: { total: 0, limit: 20, offset: 0 } }
  const content = (backendPage.content || []).map(adaptEdition)
  return {
    data: content,
    meta: {
      total: backendPage.page?.totalElements ?? backendPage.totalElements ?? 0,
      limit: backendPage.page?.size ?? backendPage.size ?? 20,
      offset: backendPage.page?.number ?? backendPage.number ?? 0,
    },
  }
}

export function adaptArticle(backendArticle) {
  if (!backendArticle) return null
  return {
    id: backendArticle.id,
    title: backendArticle.title,
    desc: backendArticle.description || '',
    page: backendArticle.page,
    order: backendArticle.order,
  }
}

export function adaptArticlesList(backendArticles) {
  return (backendArticles || []).map(adaptArticle)
}

export function adaptFavoriteResponse(backendFav) {
  if (!backendFav) return null
  return {
    editionId: backendFav.editionId,
    createdAt: backendFav.createdAt,
  }
}

export function adaptFlipbookResponse(backendFlipbook) {
  if (!backendFlipbook) return null
  return {
    processingState: backendFlipbook.processingState,
    generatedAt: backendFlipbook.generatedAt,
    pages: (backendFlipbook.pages || []).map((p) => ({
      order: p.order,
      type: p.type?.toLowerCase() === 'capa' ? 'cover' : 'content',
    })),
  }
}
