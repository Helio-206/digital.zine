import { useState, useEffect } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import * as editionsApi from '../../api/editions'
import * as magazinesApi from '../../api/magazines'
import type { Magazine } from '../../types'

interface ArticleForm {
  title: string
  desc: string
  page: number
}

interface EditionFormState {
  theme: string
  tagline: string
  description: string
  number: number
  releaseDate: string
  price: number
  free: boolean
  published: boolean
  magazineId: string
}

const EMPTY_FORM: EditionFormState = {
  theme: '',
  tagline: '',
  description: '',
  number: 1,
  releaseDate: '',
  price: 0,
  free: false,
  published: false,
  magazineId: '',
}

const EditionForm = () => {
  const { id } = useParams()
  const navigate = useNavigate()
  const isEditing = id && id !== 'new'

  const [form, setForm] = useState<EditionFormState>({ ...EMPTY_FORM })
  const [magazines, setMagazines] = useState<Magazine[]>([])
  const [loading, setLoading] = useState(isEditing)
  const [saving, setSaving] = useState(false)
  const [saved, setSaved] = useState(false)
  const [articles, setArticles] = useState<ArticleForm[]>([])
  const [tagsStr, setTagsStr] = useState('')

  const numId = Number(id)

  useEffect(() => {
    window.scrollTo(0, 0)
    magazinesApi.list().then(setMagazines).catch(() => {})

    if (isEditing) {
      setLoading(true)
      Promise.all([
        editionsApi.getById(numId),
        editionsApi.listArticles(numId).catch(() => []),
        editionsApi.listTags(numId).catch(() => []),
      ]).then(([ed, arts, tgs]) => {
        if (ed) {
          setForm({
            theme: ed.title || '',
            tagline: ed.subtitle || '',
            description: ed.description || '',
            number: ed.vol || 1,
            releaseDate: ed.dateIso || '',
            price: parseFloat(String(ed.price || '0').replace(/[^0-9]/g, '')) || 0,
            free: ed.isFree || false,
            published: ed.published,
            magazineId: String(ed.magazineId || ''),
          })
          setArticles(arts.map((a: { title: string; desc: string; page: number }) => ({ title: a.title, desc: a.desc, page: a.page })))
          setTagsStr((tgs || []).join(', '))
        }
      }).catch(() => {}).finally(() => setLoading(false))
    }
  }, [isEditing, numId])

  const set = (key: keyof EditionFormState, value: string | number | boolean) => setForm((prev) => ({ ...prev, [key]: value }))

  const handleArticleChange = (index: number, key: keyof ArticleForm, value: string | number) => {
    const updated = [...articles]
    updated[index] = { ...updated[index], [key]: value as never }
    setArticles(updated)
  }

  const addArticle = () => {
    setArticles([...articles, { title: '', desc: '', page: 0 }])
  }

  const removeArticle = (index: number) => {
    setArticles(articles.filter((_, i) => i !== index))
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!form.theme.trim() || !form.magazineId) {
      alert('Preencha o título e selecione uma revista.')
      return
    }

    setSaving(true)
    try {
      const body = {
        magazineId: Number(form.magazineId),
        theme: form.theme,
        tagline: form.tagline || undefined,
        description: form.description || undefined,
        number: Number(form.number),
        releaseDate: form.releaseDate || undefined,
        price: form.price,
        free: form.free,
        published: form.published,
      }

      let editionId: number
      if (isEditing) {
        await editionsApi.update(numId, body)
        editionId = numId
      } else {
        const created = await editionsApi.create(body)
        if (!created) throw new Error('Create returned null')
        editionId = created.id
      }

      const tagList = tagsStr.split(',').map((t) => t.trim()).filter(Boolean)
      const existingTags: string[] = isEditing ? (await editionsApi.listTags(editionId).catch(() => [])) : []
      const toRemove = existingTags.filter((t) => !tagList.includes(t))
      const toAdd = tagList.filter((t) => !existingTags.includes(t))
      for (const tag of toRemove) {
        await editionsApi.removeTag(editionId, tag).catch(() => {})
      }
      for (const tag of toAdd) {
        await editionsApi.addTag(editionId, tag).catch(() => {})
      }

      const existingArticles: { id: number; title: string; page: number }[] = isEditing ? (await editionsApi.listArticles(editionId).catch(() => [])) : []
      for (const a of existingArticles) {
        const match = articles.find((na) => na.title === a.title && na.page === a.page)
        if (!match) {
          await editionsApi.deleteArticle(editionId, a.id).catch(() => {})
        }
      }
      for (let i = 0; i < articles.length; i++) {
        const a = articles[i]
        const existing = existingArticles[i]
        const articleBody = { title: a.title, description: a.desc || undefined, page: a.page, order: i + 1 }
        if (existing) {
          await editionsApi.updateArticle(editionId, existing.id, articleBody).catch(() => {})
        } else {
          await editionsApi.createArticle(editionId, articleBody).catch(() => {})
        }
      }

      setSaved(true)
      setTimeout(() => navigate('/admin/editions'), 1200)
    } catch {
      alert('Erro ao guardar edição.')
    } finally {
      setSaving(false)
    }
  }

  if (loading) {
    return (
      <div className="ad-editions">
        <div className="ad-page-header">
          <h1 className="ad-page-title">A carregar...</h1>
        </div>
      </div>
    )
  }

  if (saved) {
    return (
      <div className="ad-editions">
        <div className="ad-page-header">
          <h1 className="ad-page-title">Edicao guardada</h1>
          <p className="ad-page-desc" style={{ color: 'var(--accent-terminal)' }}>{form.theme} foi salva com sucesso.</p>
          <button className="ad-btn ad-btn--primary" onClick={() => navigate('/admin/editions')}>
            Voltar as edicoes
          </button>
        </div>
      </div>
    )
  }

  return (
    <div className="ad-editions">
      <div className="ad-page-header">
        <h1 className="ad-page-title">{isEditing ? 'Editar Edicao' : 'Nova Edicao'}</h1>
        <button className="ad-btn" onClick={() => navigate('/admin/editions')}>Cancelar</button>
      </div>

      <form className="ad-form" onSubmit={handleSubmit}>
        <div className="ad-form__grid ad-form__grid--4">
          <div className="ad-form__field">
            <label className="ad-form__label">Revista</label>
            <select className="ad-form__select" value={form.magazineId} onChange={(e) => set('magazineId', e.target.value)} required>
              <option value="">Selecionar revista</option>
              {magazines.map((m) => (
                <option key={m.id} value={m.id}>{m.name}</option>
              ))}
            </select>
          </div>
          <div className="ad-form__field">
            <label className="ad-form__label">Numero (Vol.)</label>
            <input className="ad-form__input" type="number" value={form.number} onChange={(e) => set('number', Number(e.target.value))} required />
          </div>
          <div className="ad-form__field">
            <label className="ad-form__label">Data de Lancamento</label>
            <input className="ad-form__input" type="date" value={form.releaseDate} onChange={(e) => set('releaseDate', e.target.value)} />
          </div>
          <div className="ad-form__field">
            <label className="ad-form__label">Preco (AKZ)</label>
            <input className="ad-form__input" type="number" value={form.price} onChange={(e) => set('price', Number(e.target.value))} disabled={form.free} min={0} />
          </div>
        </div>

        <div className="ad-form__grid">
          <div className="ad-form__field">
            <label className="ad-form__label">Titulo (Tema)</label>
            <input className="ad-form__input" value={form.theme} onChange={(e) => set('theme', e.target.value)} placeholder="Titulo da edicao" required />
          </div>
          <div className="ad-form__field">
            <label className="ad-form__label">Subtitulo (Tagline)</label>
            <input className="ad-form__input" value={form.tagline} onChange={(e) => set('tagline', e.target.value)} placeholder="Subtitulo (opcional)" />
          </div>
        </div>

        <div className="ad-form__field">
          <label className="ad-form__label">Descricao</label>
          <textarea className="ad-form__textarea" value={form.description} onChange={(e) => set('description', e.target.value)} placeholder="Breve descricao" rows={3} />
        </div>

        <div className="ad-form__grid ad-form__grid--2">
          <div className="ad-form__field">
            <label className="ad-form__label">Gratuita ou Paga?</label>
            <div className="ad-toggle">
              <button type="button" className={`ad-toggle__btn ${form.free ? 'ad-toggle__btn--active' : ''}`} onClick={() => set('free', true)}>Gratuita</button>
              <button type="button" className={`ad-toggle__btn ${!form.free ? 'ad-toggle__btn--active' : ''}`} onClick={() => { set('free', false); if (form.price === 0) set('price', 1000) }}>Paga</button>
            </div>
          </div>
          <div className="ad-form__field">
            <label className="ad-form__label">Estado</label>
            <div className="ad-toggle">
              <button type="button" className={`ad-toggle__btn ${form.published ? 'ad-toggle__btn--active' : ''}`} onClick={() => set('published', true)}>Publicado</button>
              <button type="button" className={`ad-toggle__btn ${!form.published ? 'ad-toggle__btn--active' : ''}`} onClick={() => set('published', false)}>Rascunho</button>
            </div>
          </div>
        </div>

        <div className="ad-form__field">
          <label className="ad-form__label">Tags (separadas por virgula)</label>
          <input className="ad-form__input" value={tagsStr} onChange={(e) => setTagsStr(e.target.value)} placeholder="Tecnologia, Inovacao, Angola" />
        </div>

        <div className="ad-form__section">
          <div className="ad-form__section-header">
            <h3 className="ad-form__section-title">Artigos</h3>
            <button type="button" className="ad-btn-sm" onClick={addArticle}>+ Adicionar artigo</button>
          </div>
          {articles.map((article, i) => (
            <div key={i} className="ad-form__article-row">
              <input className="ad-form__input" value={article.title} onChange={(e) => handleArticleChange(i, 'title', e.target.value)} placeholder="Titulo do artigo" />
              <input className="ad-form__input" value={article.desc} onChange={(e) => handleArticleChange(i, 'desc', e.target.value)} placeholder="Descricao" />
              <input className="ad-form__input ad-form__input--sm" type="number" value={article.page} onChange={(e) => handleArticleChange(i, 'page', Number(e.target.value))} placeholder="Pag." />
              <button type="button" className="ad-btn-sm ad-btn-sm--danger" onClick={() => removeArticle(i)}>X</button>
            </div>
          ))}
        </div>

        <div className="ad-form__actions">
          <button type="submit" className="ad-btn ad-btn--primary" disabled={saving}>
            {saving ? 'A guardar...' : isEditing ? 'Guardar alteracoes' : 'Criar edicao'}
          </button>
        </div>
      </form>
    </div>
  )
}

export default EditionForm
