import { createContext, useContext, useState, useCallback, useEffect, type ReactNode } from 'react'
import * as authApi from '../api/auth'
import { getSession, setSession, clearSession, isExpired } from '../api/session'
import { mapRole } from '../api/roles'
import type { User, AuthResponse, LoginResponse } from '../types'

interface AuthContextType {
  user: User | null
  login: (email: string, password: string) => Promise<LoginResponse>
  register: (fields: Record<string, unknown>) => Promise<LoginResponse>
  logout: () => void
}

const AuthContext = createContext<AuthContextType | null>(null)

const toUser = (backendUser: { id: number; firstName: string; lastName: string; email: string; role: string; editorOf: number[] }): User => {
  const role = mapRole(backendUser.role) as User['role']
  return {
    id: backendUser.id,
    email: backendUser.email,
    name: [backendUser.firstName, backendUser.lastName].filter(Boolean).join(' '),
    role,
    readerId: role === 'reader' ? backendUser.id : undefined,
    editorOf: backendUser.editorOf || [],
  }
}

const persistSession = (authResponse: AuthResponse): User => {
  const user = toUser(authResponse.user)
  setSession({
    token: authResponse.token,
    tokenType: authResponse.tokenType,
    expiresAt: Date.now() + authResponse.expiresIn * 1000,
    ...user,
  })
  return user
}

const userFromSession = (session: { [key: string]: unknown }): User => ({
  id: session.id as number,
  email: session.email as string,
  name: session.name as string,
  role: session.role as User['role'],
  readerId: session.readerId as number | undefined,
  editorOf: session.editorOf as number[],
})

export const AuthProvider = ({ children }: { children: ReactNode }) => {
  const [user, setUser] = useState<User | null>(() => {
    const session = getSession()
    return session && !isExpired(session) ? userFromSession(session) : null
  })

  useEffect(() => {
    const onCleared = () => setUser(null)
    window.addEventListener('fititel:session-cleared', onCleared)
    return () => window.removeEventListener('fititel:session-cleared', onCleared)
  }, [])

  const login = useCallback(async (email: string, password: string): Promise<LoginResponse> => {
    try {
      const response = await authApi.login(email, password) as AuthResponse
      const loggedInUser = persistSession(response)
      setUser(loggedInUser)
      return { ok: true, user: loggedInUser }
    } catch (err) {
      return { ok: false, message: (err as Error).message || 'Email ou palavra-passe incorrectos.' }
    }
  }, [])

  const register = useCallback(async (fields: Record<string, unknown>): Promise<LoginResponse> => {
    try {
      const response = await authApi.register(fields) as AuthResponse
      const registeredUser = persistSession(response)
      setUser(registeredUser)
      return { ok: true, user: registeredUser }
    } catch (err) {
      return { ok: false, message: (err as Error).message || 'Não foi possível criar a conta.' }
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

export const useAuth = (): AuthContextType => {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used within AuthProvider')
  return ctx
}
