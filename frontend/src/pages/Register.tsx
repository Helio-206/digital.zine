import { useState, useEffect, useRef } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const Register = () => {
  const navigate = useNavigate()
  const { register, user } = useAuth()
  const [form, setForm] = useState({
    firstName: '',
    lastName: '',
    email: '',
    dateOfBirth: '',
    password: '',
    confirm: '',
  })
  const [error, setError] = useState('')
  const [touched, setTouched] = useState({
    firstName: false,
    lastName: false,
    email: false,
    dateOfBirth: false,
    password: false,
    confirm: false,
  })
  const [submitting, setSubmitting] = useState(false)
  const redirected = useRef(false)

  useEffect(() => {
    window.scrollTo(0, 0)
  }, [])

  useEffect(() => {
    if (user && !redirected.current) {
      redirected.current = true
      navigate('/library', { replace: true })
    }
  }, [user, navigate])

  const set = (field: string) => (e: React.ChangeEvent<HTMLInputElement>) => setForm((p) => ({ ...p, [field]: e.target.value }))
  const blur = (field: string) => () => setTouched((p) => ({ ...p, [field]: true }))

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    setTouched({
      firstName: true,
      lastName: true,
      email: true,
      dateOfBirth: true,
      password: true,
      confirm: true,
    })

    const { firstName, lastName, email, dateOfBirth, password, confirm } = form
    if (!firstName.trim() || !lastName.trim() || !email.trim() || !dateOfBirth || !password.trim() || !confirm.trim()) {
      return
    }
    if (password !== confirm) {
      setError('As palavras-passe não coincidem.')
      return
    }
    if (password.length < 8) {
      setError('A palavra-passe deve ter pelo menos 8 caracteres.')
      return
    }

    setSubmitting(true)
    setError('')

    const result = await register({ firstName, lastName, email, password, dateOfBirth })
    if (result.ok) {
      navigate('/library')
    } else {
      setError(result.message || 'Erro desconhecido')
      setSubmitting(false)
    }
  }

  return (
    <main className="login">
      <div className="login__inner container">
        <div className="login__panel">
          <div className="login__header">
            <span className="login__eyebrow">[REGISTER]</span>
            <h1 className="login__title">Criar conta</h1>
            <p className="login__subtitle">Aceda a todas as edições da FITITEL</p>
          </div>

          {error && (
            <div className="login__error">
              <span className="login__error-icon">!</span>
              {error}
            </div>
          )}

          <form className="login__form" onSubmit={handleSubmit} noValidate>
            <div className="login__field">
              <label className="login__label" htmlFor="firstName">Nome próprio</label>
              <input
                id="firstName"
                type="text"
                className={`login__input ${touched.firstName && !form.firstName.trim() ? 'login__input--error' : ''}`}
                placeholder="O seu nome"
                value={form.firstName}
                onChange={set('firstName')}
                onBlur={blur('firstName')}
                autoComplete="given-name"
                autoFocus
              />
              {touched.firstName && !form.firstName.trim() && (
                <span className="login__field-error">Indique o seu nome próprio</span>
              )}
            </div>

            <div className="login__field">
              <label className="login__label" htmlFor="lastName">Apelido</label>
              <input
                id="lastName"
                type="text"
                className={`login__input ${touched.lastName && !form.lastName.trim() ? 'login__input--error' : ''}`}
                placeholder="O seu apelido"
                value={form.lastName}
                onChange={set('lastName')}
                onBlur={blur('lastName')}
                autoComplete="family-name"
              />
              {touched.lastName && !form.lastName.trim() && (
                <span className="login__field-error">Indique o seu apelido</span>
              )}
            </div>

            <div className="login__field">
              <label className="login__label" htmlFor="email">Email</label>
              <input
                id="email"
                type="email"
                className={`login__input ${touched.email && !form.email.trim() ? 'login__input--error' : ''}`}
                placeholder="seu@email.com"
                value={form.email}
                onChange={set('email')}
                onBlur={blur('email')}
                autoComplete="email"
              />
              {touched.email && !form.email.trim() && (
                <span className="login__field-error">Indique o seu email</span>
              )}
            </div>

            <div className="login__field">
              <label className="login__label" htmlFor="dateOfBirth">Data de nascimento</label>
              <input
                id="dateOfBirth"
                type="date"
                className={`login__input ${touched.dateOfBirth && !form.dateOfBirth ? 'login__input--error' : ''}`}
                value={form.dateOfBirth}
                onChange={set('dateOfBirth')}
                onBlur={blur('dateOfBirth')}
                autoComplete="bday"
              />
              {touched.dateOfBirth && !form.dateOfBirth && (
                <span className="login__field-error">Indique a sua data de nascimento</span>
              )}
            </div>

            <div className="login__field">
              <label className="login__label" htmlFor="password">Palavra-passe</label>
              <input
                id="password"
                type="password"
                className={`login__input ${touched.password && !form.password.trim() ? 'login__input--error' : ''}`}
                placeholder="Mínimo 8 caracteres"
                value={form.password}
                onChange={set('password')}
                onBlur={blur('password')}
                autoComplete="new-password"
              />
              {touched.password && !form.password.trim() && (
                <span className="login__field-error">Introduza uma palavra-passe</span>
              )}
            </div>

            <div className="login__field">
              <label className="login__label" htmlFor="confirm">Confirmar palavra-passe</label>
              <input
                id="confirm"
                type="password"
                className={`login__input ${touched.confirm && (!form.confirm.trim() || form.password !== form.confirm) ? 'login__input--error' : ''}`}
                placeholder="Repita a palavra-passe"
                value={form.confirm}
                onChange={set('confirm')}
                onBlur={blur('confirm')}
                autoComplete="new-password"
              />
              {touched.confirm && !form.confirm.trim() && (
                <span className="login__field-error">Confirme a palavra-passe</span>
              )}
              {touched.confirm && form.confirm.trim() && form.password !== form.confirm && (
                <span className="login__field-error">As palavras-passe não coincidem</span>
              )}
            </div>

            <button
              type="submit"
              className="btn login__submit"
              disabled={submitting}
            >
              {submitting ? 'A criar conta...' : 'Criar conta'}
            </button>
          </form>

          <div className="login__footer">
            <p className="login__register">
              Já tem conta?{' '}
              <Link to="/login" className="login__register-link">Entrar</Link>
            </p>
          </div>
        </div>
      </div>
    </main>
  )
}

export default Register
