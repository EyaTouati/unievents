import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'
import NotificationBell from './NotificationBell.jsx'
import { Icon, initials } from '../utils/format.jsx'

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/')
  }

  return (
    <header className="navbar">
      <div className="container navbar-inner">
        <Link to="/" className="brand">
          <span className="brand-mark"><Icon name="ticket" size={18} /></span>
          UniEvents
        </Link>
        <nav className="nav-links">
          <NavLink to="/" end>Événements</NavLink>
          {user && <NavLink to="/dashboard">Tableau de bord</NavLink>}
          {user?.role === 'STUDENT' && <NavLink to="/my-registrations">Mes inscriptions</NavLink>}
          {(user?.role === 'ORGANIZER' || user?.role === 'ADMIN') && <NavLink to="/organizer/events">Mes événements</NavLink>}
          {user?.role === 'ADMIN' && (
            <>
              <NavLink to="/admin/users">Utilisateurs</NavLink>
              <NavLink to="/admin/categories">Catégories</NavLink>
              <NavLink to="/admin/events">Tous les événements</NavLink>
            </>
          )}
        </nav>
        <div className="nav-user">
          {user ? (
            <>
              <NotificationBell />
              <NavLink to="/profile" className="user-chip" title="Mon profil">
                <span className="avatar">{initials(user.firstName, user.lastName)}</span>
                <span><b>{user.firstName}</b><small>{roleLabel(user.role)}</small></span>
              </NavLink>
              <button className="icon-btn" onClick={handleLogout} title="Se déconnecter" aria-label="Se déconnecter">
                <Icon name="logout" size={19} />
              </button>
            </>
          ) : (
            <>
              <NavLink to="/login" className="nav-login">Se connecter</NavLink>
              <Link to="/register" className="btn btn-primary">Créer un compte</Link>
            </>
          )}
        </div>
      </div>
    </header>
  )
}

function roleLabel(role) {
  return { ADMIN: 'Administrateur', ORGANIZER: 'Organisateur', STUDENT: 'Étudiant' }[role] || role
}
