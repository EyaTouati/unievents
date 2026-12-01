import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api, { errorMessage } from '../../api/client.js'
import { Badge, EVENT_STATUS, formatDateTime } from '../../utils/format.jsx'

/** Modération : l'administrateur voit tous les événements et peut les annuler ou les supprimer. */
export default function AdminEventsPage() {
  const [events, setEvents] = useState([])
  const [error, setError] = useState('')

  const load = () => api.get('/admin/events').then(({ data }) => setEvents(data)).catch((err) => setError(errorMessage(err)))
  useEffect(() => { load() }, [])

  const run = async (request, text) => {
    if (!window.confirm(text)) return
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
      <h1>Tous les événements</h1>
      <p className="muted">{events.length} événement(s), tous statuts confondus.</p>
      {error && <div className="alert alert-error">{error}</div>}
      <div className="card table-wrap">
        <table>
          <thead><tr><th>Événement</th><th>Organisateur</th><th>Date</th><th>Statut</th><th>Inscrits</th><th></th></tr></thead>
          <tbody>
            {events.map((e) => (
              <tr key={e.id}>
                <td><Link to={`/events/${e.id}`}>{e.title}</Link></td>
                <td>{e.organizerName}</td>
                <td>{formatDateTime(e.startDate)}</td>
                <td><Badge map={EVENT_STATUS} value={e.status} /></td>
                <td>{e.takenPlaces} / {e.capacity}</td>
                <td>
                  <div className="actions">
                    {(e.status === 'DRAFT' || e.status === 'PUBLISHED') && (
                      <button className="btn btn-sm btn-danger" onClick={() => run(() => api.patch(`/events/${e.id}/cancel`), 'Annuler cet événement ?')}>Annuler</button>
                    )}
                    <button className="btn btn-sm btn-ghost" onClick={() => run(() => api.delete(`/events/${e.id}`), 'Supprimer cet événement ?')}>Supprimer</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
