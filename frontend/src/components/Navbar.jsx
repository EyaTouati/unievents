import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext.jsx'
import NotificationBell from './NotificationBell.jsx'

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
        <Link to="/" className="brand">Uni<span>Events</span></Link>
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
              <NavLink to="/profile" className="user-chip">{user.firstName} · {roleLabel(user.role)}</NavLink>
              <button className="btn btn-ghost" onClick={handleLogout}>Déconnexion</button>
            </>
          ) : (
            <>
              <NavLink to="/login">Connexion</NavLink>
              <Link to="/register" className="btn btn-primary">Créer un compte</Link>
            </>
          )}
        </div>
      </div>
    </header>
  )
}

function roleLabel(role) {
  return { ADMIN: 'Admin', ORGANIZER: 'Organisateur', STUDENT: 'Étudiant' }[role] || role
}
