// Session persistence. Kept under the same localStorage key the app already
// used (`fittel_user`) so unrelated code that still reads it directly (e.g.
// the mock activity log) keeps working untouched.
const KEY = 'fittel_user'

export function getSession() {
  try {
    const raw = localStorage.getItem(KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}

export function isExpired(session) {
  return !session?.expiresAt || Date.now() >= session.expiresAt
}

export function getToken() {
  const session = getSession()
  if (!session?.token || isExpired(session)) return null
  return session.token
}

export function setSession(session) {
  localStorage.setItem(KEY, JSON.stringify(session))
}

// Clearing dispatches an event so any mounted AuthProvider can drop its user
// state even when the clear was triggered from outside React (a 401 from the
// API client), not just from an explicit logout() call.
export function clearSession() {
  localStorage.removeItem(KEY)
  window.dispatchEvent(new Event('fititel:session-cleared'))
}
