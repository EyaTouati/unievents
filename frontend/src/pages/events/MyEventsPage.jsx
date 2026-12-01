import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api, { errorMessage } from '../../api/client.js'
import { Badge, EVENT_STATUS, formatDateTime } from '../../utils/format.jsx'

export default function MyEventsPage() {
  const [events, setEvents] = useState([])
  const [error, setError] = useState('')

  const load = () => {
    api.get('/events/mine').then(({ data }) => setEvents(data)).catch((err) => setError(errorMessage(err)))
  }

  useEffect(load, [])

  const action = async (request, confirmText) => {
    if (confirmText && !window.confirm(confirmText)) return
    setError('')
    try {
      await request()
      load()
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Mes événements</h1>
          <p className="muted">Créez, publiez et suivez vos événements.</p>
        </div>
        <Link to="/organizer/events/new" className="btn btn-primary">+ Nouvel événement</Link>
      </div>
      {error && <div className="alert alert-error">{error}</div>}
      {events.length === 0 ? (
        <div className="empty card">Vous n'avez encore créé aucun événement.</div>
      ) : (
        <div className="card table-wrap">
          <table>
            <thead>
              <tr><th>Événement</th><th>Date</th><th>Statut</th><th>Places</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {events.map((e) => (
                <tr key={e.id}>
                  <td><Link to={`/events/${e.id}`}>{e.title}</Link><div className="muted">{e.categoryName}</div></td>
                  <td>{formatDateTime(e.startDate)}</td>
                  <td><Badge map={EVENT_STATUS} value={e.status} /></td>
                  <td>{e.takenPlaces} / {e.capacity}</td>
                  <td>
                    <div className="actions">
                      <Link className="btn btn-sm btn-outline" to={`/organizer/events/${e.id}/registrations`}>Inscrits</Link>
                      {(e.status === 'DRAFT' || e.status === 'PUBLISHED') && (
                        <Link className="btn btn-sm btn-outline" to={`/organizer/events/${e.id}/edit`}>Modifier</Link>
                      )}
                      {e.status === 'DRAFT' && (
                        <button className="btn btn-sm btn-success" onClick={() => action(() => api.patch(`/events/${e.id}/publish`))}>Publier</button>
                      )}
                      {(e.status === 'DRAFT' || e.status === 'PUBLISHED') && (
                        <button className="btn btn-sm btn-danger"
                          onClick={() => action(() => api.patch(`/events/${e.id}/cancel`), 'Annuler cet événement ? Les inscrits seront prévenus.')}>
                          Annuler
                        </button>
                      )}
                      {e.takenPlaces === 0 && (
                        <button className="btn btn-sm btn-ghost"
                          onClick={() => action(() => api.delete(`/events/${e.id}`), 'Supprimer définitivement cet événement ?')}>
                          Supprimer
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  )
}
