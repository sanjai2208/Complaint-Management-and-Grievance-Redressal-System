import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'

export default function NavBar() {
  const { user, roles, logout } = useAuth()
  return (
    <nav className="bg-white shadow">
      <div className="container flex items-center justify-between py-3">
        <div className="space-x-4">
          <Link to="/" className="font-semibold">CMS</Link>
          {(roles.includes('STAFF') || roles.includes('ADMIN')) && (
            <Link to="/staff" className="text-blue-600 hover:underline">Staff</Link>
          )}
        </div>
        <div>
          {user ? (
            <div className="flex items-center gap-3">
              <span className="text-sm text-gray-600">{user.email} ({roles.join(', ')})</span>
              <button onClick={logout}>Logout</button>
            </div>
          ) : (
            <div className="space-x-3">
              <Link className="text-blue-600 hover:underline" to="/login">Login</Link>
              <Link className="text-blue-600 hover:underline" to="/register">Register</Link>
            </div>
          )}
        </div>
      </div>
    </nav>
  )
}
