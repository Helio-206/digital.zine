import { useState, useEffect } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import * as editionsApi from '../../api/editions'
import type { Edition } from '../../types'

const Editions = () => {
  const navigate = useNavigate()
  const [editions, setEditions] = useState<Edition[]>([])
  const [loading, setLoading] = useState(true)
  const [confirmId, setConfirmId] = useState<number | null>(null)

  const fetchEditions = () => {
    setLoading(true)
    editionsApi.list({ page: 0, size: 100 }).then((res) => {
      setEditions(res.data || [])
    }).catch(() => {
      setEditions([])
    }).finally(() => {
      setLoading(false)
    })
  }

  useEffect(() => { fetchEditions() }, [])

  const handleDelete = async (id: number) => {
    try {
      await editionsApi.remove(id)
      setEditions((prev) => prev.filter((e) => e.id !== id))
    } catch {
      alert('Erro ao apagar edição.')
    }
    setConfirmId(null)
  }

  return (
    <div className="ad-editions">
      <div className="ad-page-header">
        <div>
          <h1 className="ad-page-title">Edicoes</h1>
          <p className="ad-page-desc">{editions.length} revistas no sistema</p>
        </div>
        <Link to="/admin/editions/new" className="ad-btn ad-btn--primary">
          Nova Edicao
        </Link>
      </div>

      <div className="ad-table-wrap">
        <table className="ad-table">
          <thead>
            <tr>
              <th>Vol</th>
              <th>Titulo</th>
              <th>Data</th>
              <th>Preco</th>
              <th>Estado</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr>
                <td colSpan={6} className="ad-table__empty">A carregar...</td>
              </tr>
            ) : editions.map((ed) => (
              <tr key={ed.id}>
                <td className="ad-table__mono">{ed.vol}</td>
                <td>
                  <span className="ad-table__title">{ed.title}</span>
                </td>
                <td className="ad-table__mono">{ed.date}</td>
                <td>
                  {ed.isFree ? (
                    <span className="ad-badge ad-badge--success">GRATIS</span>
                  ) : (
                    <span className="ad-table__mono">{ed.price}</span>
                  )}
                </td>
                <td><span className={`ad-badge ${ed.status === 'published' ? 'ad-badge--success' : 'ad-badge--warning'}`}>{ed.status === 'published' ? 'Publicado' : 'Rascunho'}</span></td>
                <td className="ad-table__actions">
                  <button className="ad-btn-sm" onClick={() => navigate(`/admin/editions/${ed.id}`)}>
                    Ver
                  </button>
                  <button className="ad-btn-sm ad-btn-sm--danger" onClick={() => setConfirmId(ed.id)}>
                    Apagar
                  </button>
                </td>
              </tr>
            ))}
            {!loading && editions.length === 0 && (
              <tr>
                <td colSpan={6} className="ad-table__empty">
                  Nenhuma edicao encontrada.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {confirmId && (
        <div className="ad-overlay" onClick={() => setConfirmId(null)}>
          <div className="ad-dialog" onClick={(e) => e.stopPropagation()}>
            <p className="ad-dialog__text">Tem certeza que deseja apagar esta edicao?</p>
            <div className="ad-dialog__actions">
              <button className="ad-btn" onClick={() => setConfirmId(null)}>Cancelar</button>
              <button className="ad-btn ad-btn--danger" onClick={() => handleDelete(confirmId)}>Apagar</button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default Editions
