import { Outlet, Link, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const NAV_ITEMS: Record<string, { to: string; label: string; icon: string }[]> = {
  admin: [
    { to: '/admin', label: 'Dashboard', icon: '⊞' },
    { to: '/admin/editions', label: 'Edicoes', icon: '📰' },
    { to: '/admin/editors', label: 'Editores', icon: '👤' },
    { to: '/admin/readers', label: 'Leitores', icon: '📊' },
    { to: '/admin/reports', label: 'Relatorios', icon: '📈' },
    { to: '/admin/logs', label: 'Logs', icon: '📜' },
  ],
  editor: [
    { to: '/admin', label: 'Dashboard', icon: '⊞' },
    { to: '/admin/editions', label: 'Edicoes', icon: '📰' },
  ],
}

const AdminLayout = () => {
  const { user } = useAuth()
  const location = useLocation()
  const role = user?.role || 'editor'
  const links = NAV_ITEMS[role] || NAV_ITEMS.editor

  return (
    <div className="ad-layout">
      <aside className="ad-sidebar">
        <div className="ad-sidebar__header">
          <Link to="/admin" className="ad-sidebar__logo">FITITEL</Link>
          <span className="ad-sidebar__role">
            {role === 'admin' ? 'Admin' : 'Editor'}
            <span className="ad-sidebar__status" />
          </span>
        </div>
        <nav className="ad-sidebar__nav">
          {links.map((link) => {
            const isActive = location.pathname === link.to || (link.to !== '/admin' && location.pathname.startsWith(link.to))
            return (
              <Link
                key={link.to}
                to={link.to}
                className={`ad-nav-link ${isActive ? 'ad-nav-link--active' : ''}`}
              >
                <span className="ad-nav-link__icon">{link.icon}</span>
                {link.label}
              </Link>
            )
          })}
        </nav>
        <div className="ad-sidebar__footer">
          <span className="ad-sidebar__user">
            {user?.name || 'Utilizador'} <span className="ad-sidebar__user-role">({role})</span>
          </span>
          <Link to="/" className="ad-sidebar__logout">Sair</Link>
        </div>
      </aside>
      <main className="ad-main">
        <Outlet />
      </main>
    </div>
  )
}

export default AdminLayout
