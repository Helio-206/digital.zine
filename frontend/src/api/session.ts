const KEY = 'fittel_user'

interface Session {
  token: string
  tokenType: string
  expiresAt: number
  [key: string]: unknown
}

export function getSession(): Session | null {
  try {
    const raw = localStorage.getItem(KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export function isExpired(session: Session): boolean {
  return !session?.expiresAt || Date.now() >= session.expiresAt
}

export function getToken(): string | null {
  const session = getSession()
  if (!session?.token || isExpired(session)) return null
  return session.token
}

export function setSession(session: Session): void {
  localStorage.setItem(KEY, JSON.stringify(session))
}

export function clearSession(): void {
  localStorage.removeItem(KEY)
  window.dispatchEvent(new Event('fititel:session-cleared'))
}
