import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api, { errorMessage } from '../../api/client.js'
import { useAuth } from '../../context/AuthContext.jsx'
import { Badge, EVENT_STATUS, REGISTRATION_STATUS, categoryColor, formatDateTime, initials } from '../../utils/format.jsx'

/** Tableau de bord adapté au rôle de l'utilisateur connecté. */
export default function DashboardPage() {
  const { user } = useAuth()
  const [stats, setStats] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    const url = { ADMIN: '/stats/admin', ORGANIZER: '/stats/organizer', STUDENT: '/stats/student' }[user.role]
    api.get(url).then(({ data }) => setStats(data)).catch((err) => setError(errorMessage(err)))
  }, [user.role])

  if (error) return <div className="alert alert-error">{error}</div>
  if (!stats) return <p className="muted">Chargement…</p>

  return (
    <>
      <div className="greeting">
        <span className="avatar">{initials(user.firstName, user.lastName)}</span>
        <div>
          <h1>Bonjour {user.firstName}</h1>
          <p>{{ ADMIN: 'Vue d\'ensemble de la plateforme.', ORGANIZER: 'Le suivi de vos événements.', STUDENT: 'Vos prochains rendez-vous sur le campus.' }[user.role]}</p>
        </div>
      </div>
      {user.role === 'ADMIN' && <AdminDashboard s={stats} />}
      {user.role === 'ORGANIZER' && <OrganizerDashboard s={stats} />}
      {user.role === 'STUDENT' && <StudentDashboard s={stats} />}
    </>
  )
}

function Stat({ value, label, lead }) {
  return (
    <div className={`stat ${lead ? 'lead' : ''}`}>
      <div className="stat-value">{value}</div>
      <div className="stat-label">{label}</div>
    </div>
  )
}

/** Petit graphique en barres horizontales, sans bibliothèque. */
function Bars({ rows, colored }) {
  const max = Math.max(1, ...rows.map((r) => r.count))
  if (rows.length === 0) return <p className="muted">Pas encore de données.</p>
  return (
    <div className="bars">
      {rows.map((r) => (
        <div key={r.label} className="bar-row">
          <span>{r.label}</span>
          <div className="bar-track"><div className="bar-fill" style={{ width: `${(r.count / max) * 100}%`, ...(colored ? { '--c': categoryColor(r.label) } : {}) }} /></div>
          <b>{r.count}</b>
        </div>
      ))}
    </div>
  )
}

function AdminDashboard({ s }) {
  return (
    <>
      <div className="stats">
        <Stat lead value={s.totalUsers} label={`utilisateurs (${s.students} étudiants, ${s.organizers} organisateurs)`} />
        <Stat value={s.totalEvents} label="événements au total" />
        <Stat value={s.publishedEvents} label="événements publiés" />
        <Stat value={s.activeRegistrations} label="inscriptions actives" />
      </div>
      <div className="card">
        <h2>Événements par catégorie</h2>
        <Bars rows={s.eventsByCategory} colored />
      </div>
    </>
  )
}

function OrganizerDashboard({ s }) {
  return (
    <>
      <div className="stats">
        <Stat lead value={s.eventsCount} label="événements organisés" />
        <Stat value={s.activeRegistrations} label="inscriptions actives" />
        <Stat value={s.events.reduce((sum, e) => sum + e.pending, 0)} label="demandes en attente" />
      </div>
      <div className="card table-wrap" style={{ marginBottom: 20 }}>
        <h2>Mes événements</h2>
        <table>
          <thead><tr><th>Événement</th><th>Date</th><th>Statut</th><th>Confirmés</th><th>En attente</th><th>Places restantes</th></tr></thead>
          <tbody>
            {s.events.map((e) => (
              <tr key={e.eventId}>
                <td><Link to={`/organizer/events/${e.eventId}/registrations`}>{e.title}</Link></td>
                <td>{formatDateTime(e.startDate)}</td>
                <td><Badge map={EVENT_STATUS} value={e.status} /></td>
                <td>{e.confirmed}</td>
                <td>{e.pending}</td>
                <td>{e.remaining} / {e.capacity}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <div className="card">
        <h2>Évolution des inscriptions (30 derniers jours)</h2>
        <Bars rows={s.registrationsByDay} />
      </div>
    </>
  )
}

function StudentDashboard({ s }) {
  return (
    <>
      <div className="stats">
        <Stat lead value={s.activeRegistrations} label="inscriptions en cours" />
        <Stat value={s.participations} label="participations passées" />
      </div>
      <div className="card">
        <h2>Mes prochains événements</h2>
        {s.upcoming.length === 0 ? <p className="muted">Rien de prévu pour l'instant. <Link to="/">Découvrir les événements</Link></p> : (
          <table>
            <tbody>
              {s.upcoming.map((r) => (
                <tr key={r.id}>
                  <td><Link to={`/events/${r.eventId}`}>{r.eventTitle}</Link></td>
                  <td>{formatDateTime(r.eventStartDate)}</td>
                  <td>{r.eventLocation}</td>
                  <td><Badge map={REGISTRATION_STATUS} value={r.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  )
}
