import { useState, useEffect } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import * as editionsApi from '../../api/editions'
import type { Edition, Article } from '../../types'

const EditionDetail = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const [edition, setEdition] = useState<Edition | null>(null)
  const [articles, setArticles] = useState<Article[]>([])
  const [tags, setTags] = useState<string[]>([])
  const [loading, setLoading] = useState(true)

  const numId = Number(id)

  useEffect(() => {
    window.scrollTo(0, 0)
    const fetchData = async () => {
      setLoading(true)
      try {
        const [ed, arts, tgs] = await Promise.all([
          editionsApi.getById(numId),
          editionsApi.listArticles(numId).catch(() => []),
          editionsApi.listTags(numId).catch(() => []),
        ])
        setEdition(ed)
        setArticles(arts)
        setTags(tgs)
      } catch {
        setEdition(null)
      } finally {
        setLoading(false)
      }
    }
    fetchData()
  }, [numId])

  if (loading) {
    return (
      <div className="ad-editions">
        <div className="ad-page-header">
          <h1 className="ad-page-title">A carregar...</h1>
        </div>
      </div>
    )
  }

  if (!edition) {
    return (
      <div className="ad-editions">
        <div className="ad-page-header">
          <div>
            <h1 className="ad-page-title">Edicao nao encontrada</h1>
            <p className="ad-page-desc">Nao foi possivel encontrar a edicao com ID #{id}</p>
          </div>
          <button className="ad-btn" onClick={() => navigate('/admin/editions')}>Voltar</button>
        </div>
      </div>
    )
  }

  return (
    <div className="ad-editions">
      <div className="ad-page-header">
        <div>
          <h1 className="ad-page-title">{edition.title}</h1>
          <p className="ad-page-desc">Vol. {edition.vol} &middot; {edition.date}</p>
        </div>
        <div className="ad-page-actions">
          <button className="ad-btn" onClick={() => navigate('/admin/editions')}>Voltar</button>
          <button className="ad-btn ad-btn--primary" onClick={() => navigate(`/admin/editions/${edition.id}/edit`)}>Editar</button>
        </div>
      </div>

      <div className="ad-detail">
        <div className="ad-detail__section">
          <div className="ad-detail__grid">
            <div className="ad-detail__block">
              <span className="ad-detail__block-key">Estado</span>
              <span className={`ad-badge ad-badge--success`}>Publicado</span>
            </div>
            <div className="ad-detail__block">
              <span className="ad-detail__block-key">Preco</span>
              {edition.isFree ? (
                <span className="ad-badge ad-badge--success">GRATIS</span>
              ) : (
                <span className="ad-detail__block-value">{edition.price}</span>
              )}
            </div>
            <div className="ad-detail__block">
              <span className="ad-detail__block-key">Revista</span>
              <span className="ad-detail__block-value">{edition.magazineName || '—'}</span>
            </div>
            <div className="ad-detail__block">
              <span className="ad-detail__block-key">Paginas</span>
              <span className="ad-detail__block-value ad-table__mono">{edition.pages}</span>
            </div>
          </div>
        </div>

        {edition.description && (
          <div className="ad-detail__section">
            <h3 className="ad-detail__section-title">Descricao</h3>
            <p className="ad-detail__text">{edition.description}</p>
          </div>
        )}

        {edition.overview && (
          <div className="ad-detail__section">
            <h3 className="ad-detail__section-title">Visao Geral</h3>
            <p className="ad-detail__text">{edition.overview}</p>
          </div>
        )}

        {tags.length > 0 && (
          <div className="ad-detail__section">
            <h3 className="ad-detail__section-title">Tags</h3>
            <div className="ad-detail__tags">
              {tags.map((tag, i) => (
                <span key={i} className="ad-detail__tag">{tag}</span>
              ))}
            </div>
          </div>
        )}

        <div className="ad-detail__section">
          <h3 className="ad-detail__section-title">Artigos ({articles.length})</h3>
          <div className="ad-detail__articles">
            {articles.length === 0 ? (
              <p className="ad-detail__text" style={{ color: 'var(--text-tertiary)' }}>Nenhum artigo.</p>
            ) : articles.map((a, i) => (
              <div key={a.id} className="ad-detail__article">
                <span className="ad-detail__article-page ad-table__mono">{a.page}</span>
                <div>
                  <span className="ad-detail__article-title">{a.title}</span>
                  {a.desc && <span className="ad-detail__article-desc">{a.desc}</span>}
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}

export default EditionDetail
