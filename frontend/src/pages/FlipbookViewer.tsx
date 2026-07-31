import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import * as editionsApi from '../api/editions'
import * as flipbookApi from '../api/flipbook'
import { hasPurchased, addPurchase } from '../data/mockPurchases'
import type { Edition, FlipbookData, FlipbookPage, FlipbookComment } from '../types'

const PREVIEW_PAGES = 4

const buildPlaceholderData = (edition: Edition | null) => {
  if (!edition) return null
  const total = Math.min(edition.pages || 12, 24)
  const pages: FlipbookPage[] = [
    { order: 0, type: 'cover' },
    ...Array.from({ length: total }, (_, i) => ({
      order: i + 1,
      type: 'content' as const,
    })),
  ]
  return { processingState: 'ready', generatedAt: new Date().toISOString(), vol: edition.vol, title: edition.title, pages, comments: [] as FlipbookComment[] }
}

const FlipbookViewer = () => {
  const { id } = useParams<{ id: string }>()
  const navigate = useNavigate()
  const { user } = useAuth()

  const [edition, setEdition] = useState<Edition | null>(null)
  const [flipData, setFlipData] = useState<FlipbookData | null>(null)
  const [loading, setLoading] = useState(true)
  const [currentPage, setCurrentPage] = useState(0)
  const [comments, setComments] = useState<FlipbookComment[]>([])
  const [draftComment, setDraftComment] = useState<{ pageId: number; x: number; y: number } | null>(null)
  const [draftText, setDraftText] = useState('')
  const [showComments, setShowComments] = useState(true)
  const [dismissedGate, setDismissedGate] = useState(false)

  const numId = Number(id)

  useEffect(() => {
    const fetchData = async () => {
      setLoading(true)
      try {
        const [ed, fb] = await Promise.all([
          editionsApi.getById(numId),
          flipbookApi.get(numId),
        ])
        setEdition(ed)
        if (fb) {
          setFlipData(fb)
        } else {
          setFlipData(buildPlaceholderData(ed))
        }
        setComments([])
      } catch {
        const fallbackEd = await editionsApi.getById(numId).catch(() => null)
        setEdition(fallbackEd)
        setFlipData(buildPlaceholderData(fallbackEd))
        setComments([])
      } finally {
        setLoading(false)
      }
    }
    fetchData()
  }, [numId])

  useEffect(() => {
    if (!loading && !flipData) navigate(`/edition/${id}`, { replace: true })
  }, [loading, flipData, id, navigate])

  useEffect(() => {
    document.body.style.overflow = 'hidden'
    return () => { document.body.style.overflow = 'auto' }
  }, [])

  if (loading || !flipData) return null

  const isFree = edition?.isFree ?? false
  const purchased = user?.role === 'reader' ? hasPurchased(user.readerId!, numId) : false
  const hasAccess = isFree || purchased

  const isCover = currentPage === 0
  const leftPage = flipData.pages[currentPage]
  const rightPage = isCover ? null : flipData.pages[currentPage + 1]

  const pageImageUrl = (page: FlipbookPage | undefined) => {
    if (!page) return ''
    if (page.order === 0 && edition?.cover) return edition.cover
    return flipbookApi.getPageImageUrl(numId, page.order)
  }

  const handleNext = () => {
    const maxPages = hasAccess ? flipData.pages.length : PREVIEW_PAGES + 1
    if (currentPage === 0) setCurrentPage(1)
    else if (currentPage + 2 < maxPages) setCurrentPage(currentPage + 2)
  }

  const handlePrev = () => {
    if (currentPage === 1) setCurrentPage(0)
    else if (currentPage > 1) setCurrentPage(currentPage - 2)
  }

  const handleThumbnailClick = (index: number) => {
    const maxPages = hasAccess ? flipData.pages.length : PREVIEW_PAGES + 1
    if (index >= maxPages) return
    if (index === 0) setCurrentPage(0)
    else setCurrentPage(index % 2 !== 0 ? index : index - 1)
  }

  const visibleComments = comments.filter(
    c => c.pageId === leftPage?.order || c.pageId === rightPage?.order
  )

  const handlePageClick = (e: React.MouseEvent, pageOrder: number | null | undefined) => {
    if (pageOrder == null || pageOrder === 0 || !showComments) return

    const pageCommentsCount = comments.filter(c => c.pageId === pageOrder).length
    if (pageCommentsCount >= 5) {
      alert('Esta página atingiu o limite máximo de 5 comentários.')
      return
    }

    if (e.target instanceof HTMLElement && (e.target.closest('.fb-comment') || e.target.closest('.fb-comment-input'))) return

    const rect = e.currentTarget.getBoundingClientRect()
    const x = ((e.clientX - rect.left) / rect.width) * 100
    const y = ((e.clientY - rect.top) / rect.height) * 100

    setDraftComment({ pageId: pageOrder, x, y })
    setDraftText('')
  }

  const handleSaveComment = () => {
    if (!draftText.trim() || !draftComment) return
    const newComment: FlipbookComment = {
      id: Date.now(),
      pageId: draftComment.pageId,
      user: 'Visitante (Demo)',
      timeAgo: 'agora mesmo',
      text: draftText,
      likes: 0,
      x: draftComment.x,
      y: draftComment.y,
    }
    setComments([...comments, newComment])
    setDraftComment(null)
  }

  const renderPageComments = (page: FlipbookPage | undefined) => {
    if (!page || !showComments) return null
    return visibleComments.filter(c => c.pageId === page.order).slice(0, 5).map(comment => (
      <div key={comment.id} className="fb-comment" style={{ left: `${comment.x}%`, top: `${comment.y}%` }}>
        <div className="fb-comment__header">
          <span className="fb-comment__user">{comment.user}</span>
          <span className="fb-comment__time">{comment.timeAgo} • Página {page.order}</span>
        </div>
        <p className="fb-comment__text">{comment.text}</p>
        <div className="fb-comment__footer">
          <span className="fb-comment__replies">{comment.likes} {comment.likes === 1 ? 'gosto' : 'gostos'}</span>
          <button className="fb-comment__reply-btn" title="Gostar">
            <svg width="14" height="14" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M4.318 6.318a4.5 4.5 0 000 6.364L12 20.364l7.682-7.682a4.5 4.5 0 00-6.364-6.364L12 7.636l-1.318-1.318a4.5 4.5 0 00-6.364 0z" /></svg>
          </button>
        </div>
      </div>
    ))
  }

  const renderDraftInput = (page: FlipbookPage | undefined) => {
    if (!draftComment || draftComment.pageId !== page?.order) return null
    return (
      <div className="fb-comment-input" style={{ left: `${draftComment.x}%`, top: `${draftComment.y}%` }}>
        <textarea className="fb-comment-textarea" placeholder="Escreve o teu comentário..." autoFocus value={draftText} onChange={(e) => setDraftText(e.target.value)} />
        <div className="fb-comment-actions">
          <button className="fb-comment-btn" onClick={() => setDraftComment(null)}>Cancelar</button>
          <button className="fb-comment-btn fb-comment-btn--primary" onClick={handleSaveComment}>Publicar</button>
        </div>
      </div>
    )
  }

  return (
    <div className="fb-viewer">
      <header className="fb-header">
        <button onClick={() => navigate(`/edition/${id}`)} className="fb-btn">
          <svg width="20" height="20" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M19 12H5M12 19l-7-7 7-7" /></svg>
        </button>
        <div className="fb-header__title">
          <span className="fb-header__vol">Edição {flipData.pages.length ? edition?.vol ?? '' : ''}</span>
          <span className="fb-header__name">• {edition?.title ?? ''}</span>
        </div>
        <div className="fb-header__actions">
          <span className="fb-header__page-indicator">
            {isCover ? 'Capa' : `Páginas ${leftPage?.order}-${rightPage?.order || leftPage?.order} ${!hasAccess ? '(Pré-visualização)' : `de ${flipData.pages.length}`}`}
          </span>
          <div className="fb-divider"></div>
          <button className="fb-btn fb-btn--text">
            <svg width="16" height="16" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0zM10 7v3m0 0v3m0-3h3m-3 0H7" /></svg>
            100%
          </button>
          <div className="fb-divider"></div>
          <button className={`fb-btn ${!showComments ? 'fb-btn--inactive' : ''}`} onClick={() => setShowComments(!showComments)} title={showComments ? "Ocultar comentários" : "Mostrar comentários"}>
            {showComments ? (
              <svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M15 12a3 3 0 11-6 0 3 3 0 016 0z" /><path d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z" /></svg>
            ) : (
              <svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M13.875 18.825A10.05 10.05 0 0112 19c-4.478 0-8.268-2.943-9.543-7a9.97 9.97 0 011.563-3.029m5.858.908a3 3 0 114.243 4.243M9.878 9.878l4.242 4.242M9.88 9.88l-3.29-3.29m7.532 7.532l3.29 3.29M3 3l3.59 3.59m0 0A9.953 9.953 0 0112 5c4.478 0 8.268 2.943 9.543 7a10.025 10.025 0 01-4.132 5.411m0 0L21 21" /></svg>
            )}
          </button>
          <button className="fb-btn"><svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M4 6h16M4 12h16M4 18h7" /></svg></button>
          <button className="fb-btn"><svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M20.354 15.354A9 9 0 018.646 3.646 9.003 9.003 0 0012 21a9.003 9.003 0 008.354-5.646z" /></svg></button>
          <button className="fb-btn"><svg width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M5 5a2 2 0 012-2h10a2 2 0 012 2v16l-7-3.5L5 21V5z" /></svg></button>
        </div>
      </header>

      <main className="fb-canvas">
        <button className="fb-nav-btn fb-nav-btn--prev" onClick={handlePrev} disabled={currentPage === 0}>
          <svg width="24" height="24" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M15 19l-7-7 7-7" /></svg>
        </button>

        <div className={`fb-book ${isCover ? 'fb-book--cover' : 'fb-book--spread'}`}>
          {leftPage && (
            <div className="fb-page" onClick={(e) => handlePageClick(e, leftPage.order)}>
              <img src={pageImageUrl(leftPage)} alt={`Página ${leftPage.order === 0 ? 'Capa' : leftPage.order}`} className="fb-page__img" />
              {renderPageComments(leftPage)}
              {renderDraftInput(leftPage)}
            </div>
          )}
          {rightPage && (
            <div className="fb-page fb-page--right" onClick={(e) => handlePageClick(e, rightPage.order)}>
              <img src={pageImageUrl(rightPage)} alt={`Página ${rightPage.order}`} className="fb-page__img" />
              {renderPageComments(rightPage)}
              {renderDraftInput(rightPage)}
            </div>
          )}
        </div>

        {!dismissedGate && (
          <div className="fb-gate">
            <div className="fb-gate__card">
              <span className="fb-gate__badge">PRÉ-VISUALIZAÇÃO</span>
              <h2 className="fb-gate__title">{edition?.title || ''}</h2>
              {hasAccess ? (
                <p className="fb-gate__desc">Está a visualizar o flipbook em modo de pré-visualização. Feche esta mensagem para aproveitar a leitura completa.</p>
              ) : (
                <p className="fb-gate__desc">Está a ver apenas as primeiras páginas. Adquira a edição completa para acesso a todo o conteúdo.</p>
              )}
              {!hasAccess && user?.role === 'reader' ? (
                <button className="btn btn--primary fb-gate__btn" onClick={() => { addPurchase(user.readerId!, numId); window.location.reload() }}>
                  Comprar — {edition?.price || 'AKZ 2.900'}
                </button>
              ) : !hasAccess ? (
                <button className="btn btn--primary fb-gate__btn" onClick={() => navigate('/login')}>Entrar para comprar</button>
              ) : null}
              <button className="fb-gate__dismiss" onClick={() => setDismissedGate(true)}>
                {hasAccess ? 'Começar a ler' : 'Continuar a pré-visualizar'}
              </button>
            </div>
          </div>
        )}

        <button className="fb-nav-btn fb-nav-btn--next" onClick={handleNext} disabled={!rightPage && currentPage > 0}>
          <svg width="24" height="24" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><path d="M9 5l7 7-7 7" /></svg>
        </button>
      </main>

      <footer className="fb-thumbs">
        <div className="fb-thumbs__scroll">
          {flipData.pages.map((page, i) => {
            if (i > 0 && i % 2 === 0) return null
            if (!hasAccess && i >= PREVIEW_PAGES) return null

            const isThumbCover = i === 0
            const thumbLeft = flipData.pages[i]
            const thumbRight = isThumbCover ? null : flipData.pages[i + 1]
            const isActive = isThumbCover ? currentPage === 0 : currentPage === i

            return (
              <div key={i} className={`fb-thumb-group ${isActive ? 'fb-thumb-group--active' : ''}`} onClick={() => handleThumbnailClick(i)}>
                <div className="fb-thumb-imgs">
                  <img src={pageImageUrl(thumbLeft)} alt="" className="fb-thumb-img" />
                  {thumbRight && <img src={pageImageUrl(thumbRight)} alt="" className="fb-thumb-img fb-thumb-img--right" />}
                </div>
                <span className="fb-thumb-label">
                  {isThumbCover ? 'Capa' : `${thumbLeft.order}-${thumbRight?.order || thumbLeft.order}`}
                </span>
              </div>
            )
          })}
        </div>
      </footer>
    </div>
  )
}

export default FlipbookViewer
