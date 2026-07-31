import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import type { ReactNode } from 'react'

const ReaderRoute = ({ children }: { children: ReactNode }) => {
  const { user } = useAuth()
  if (!user || user.role !== 'reader') {
    return <Navigate to="/login" replace />
  }
  return <>{children}</>
}

export default ReaderRoute
