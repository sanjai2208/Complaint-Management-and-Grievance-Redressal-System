import { Navigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function RoleGuard({ role, children }) {
  const { roles } = useAuth()
  const allowed = roles.includes('ADMIN') || roles.includes(role)
  if (!allowed) return <Navigate to="/" replace />
  return children
}
