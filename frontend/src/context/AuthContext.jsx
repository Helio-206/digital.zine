import { createContext, useContext, useState, useCallback, useEffect } from 'react'
import * as authApi from '../api/auth'
import { getSession, setSession, clearSession, isExpired } from '../api/session'
import { mapRole } from '../api/roles'

const AuthContext = createContext(null)

const toUser = (backendUser) => {
  const role = mapRole(backendUser.role)
  return {
    id: backendUser.id,
    email: backendUser.email,
    name: [backendUser.firstName, backendUser.lastName].filter(Boolean).join(' '),
    role,
    // Kept for pages not yet migrated off the old mock shape (purchases/favorites).
    readerId: role === 'reader' ? backendUser.id : undefined,
    editorOf: backendUser.editorOf || [],
  }
}

const persistSession = (authResponse) => {
  const user = toUser(authResponse.user)
  setSession({
    token: authResponse.token,
    tokenType: authResponse.tokenType,
    expiresAt: Date.now() + authResponse.expiresIn * 1000,
    ...user,
  })
  return user
}

const userFromSession = (session) => {
  const { token, tokenType, expiresAt, ...user } = session
  return user
}

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    const session = getSession()
    return session && !isExpired(session) ? userFromSession(session) : null
  })

  // A 401 from the API client clears the session outside of React; reflect
  // that here so protected routes redirect instead of trusting a stale user.
  useEffect(() => {
    const onCleared = () => setUser(null)
    window.addEventListener('fititel:session-cleared', onCleared)
    return () => window.removeEventListener('fititel:session-cleared', onCleared)
  }, [])

  const login = useCallback(async (email, password) => {
    try {
      const response = await authApi.login(email, password)
      const loggedInUser = persistSession(response)
      setUser(loggedInUser)
      return { ok: true, user: loggedInUser }
    } catch (err) {
      return { ok: false, message: err.message || 'Email ou palavra-passe incorrectos.' }
    }
  }, [])

  const register = useCallback(async (fields) => {
    try {
      const response = await authApi.register(fields)
      const registeredUser = persistSession(response)
      setUser(registeredUser)
      return { ok: true, user: registeredUser }
    } catch (err) {
      return { ok: false, message: err.message || 'Não foi possível criar a conta.' }
    }
  }, [])

  const logout = useCallback(() => {
    clearSession()
    setUser(null)
  }, [])

  return (
    <AuthContext.Provider value={{ user, login, register, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
