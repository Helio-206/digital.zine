import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import type { ReactNode } from 'react'

export const ProtectedRoute = ({ children }: { children: ReactNode }) => {
  const { user } = useAuth()
  if (!user || (user.role !== 'admin' && user.role !== 'editor')) {
    return <Navigate to="/admin/login" replace />
  }
  return <>{children}</>
}

export const RequireRole = ({ role, children, fallback }: { role: string; children: ReactNode; fallback?: ReactNode }) => {
  const { user } = useAuth()
  if (!user) return <Navigate to="/admin/login" replace />
  if (user.role !== role) {
    return <>{fallback || <Navigate to="/admin" replace />}</>
  }
  return <>{children}</>
}
