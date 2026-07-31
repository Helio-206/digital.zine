import { useState, useEffect, useRef } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'

const AdminLogin = () => {
  const { user, login, logout } = useAuth()
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [touched, setTouched] = useState({ email: false, password: false })
  const [submitting, setSubmitting] = useState(false)
  const redirected = useRef(false)

  useEffect(() => {
    document.body.style.background = '#0B1120'
    return () => { document.body.style.background = '' }
  }, [])

  useEffect(() => {
    if (user && (user.role === 'admin' || user.role === 'editor') && !redirected.current) {
      redirected.current = true
      navigate('/admin', { replace: true })
    }
  }, [user, navigate])

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setTouched({ email: true, password: true })
    if (!email.trim() || !password.trim()) return

    setSubmitting(true)
    const result = await login(email.trim(), password.trim())
    if (!result.ok) {
      setError(result.message || 'Erro desconhecido')
      setSubmitting(false)
      return
    }
    if (result.user && result.user.role !== 'admin' && result.user.role !== 'editor') {
      logout()
      setError('Esta conta não tem acesso à área de gestão.')
      setSubmitting(false)
      return
    }
    navigate('/admin', { replace: true })
  }

  return (
    <div className="ad-login">
      <div className="ad-login__panel">
        <div className="ad-login__header">
          <div className="ad-login__logo">
            FITITEL <span>Gestao</span>
          </div>
          <p className="ad-login__desc">
            Acesso reservado a equipa editorial
          </p>
        </div>

        <form className="ad-login__form" onSubmit={handleSubmit} noValidate>
          {error && <div className="ad-login__error">{error}</div>}

          <div className="ad-login__field">
            <label className="ad-login__label" htmlFor="admin-email">Email</label>
            <input
              id="admin-email"
              type="email"
              className={`ad-login__input ${touched.email && !email.trim() ? 'ad-login__input--error' : ''}`}
              placeholder="seu@email.com"
              value={email}
              onChange={(e) => { setEmail(e.target.value); setError('') }}
              onBlur={() => setTouched((p) => ({ ...p, email: true }))}
              autoFocus
            />
          </div>

          <div className="ad-login__field">
            <label className="ad-login__label" htmlFor="admin-password">Palavra-passe</label>
            <input
              id="admin-password"
              type="password"
              className={`ad-login__input ${touched.password && !password.trim() ? 'ad-login__input--error' : ''}`}
              placeholder="••••••••"
              value={password}
              onChange={(e) => { setPassword(e.target.value); setError('') }}
              onBlur={() => setTouched((p) => ({ ...p, password: true }))}
            />
          </div>

          <button type="submit" className="ad-login__submit" disabled={submitting}>
            {submitting ? 'A entrar...' : 'Entrar'}
          </button>
        </form>

        <a href="/" className="ad-login__back">Voltar ao site</a>
      </div>
    </div>
  )
}

export default AdminLogin
