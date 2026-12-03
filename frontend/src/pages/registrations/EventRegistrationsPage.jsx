import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import api, { errorMessage } from '../../api/client.js'
import { Badge, REGISTRATION_STATUS, formatDateTime } from '../../utils/format.jsx'

/** L'organisateur voit les inscrits de son événement et traite les demandes en attente. */
export default function EventRegistrationsPage() {
  const { id } = useParams()
  const [event, setEvent] = useState(null)
  const [registrations, setRegistrations] = useState([])
  const [status, setStatus] = useState('')
  const [error, setError] = useState('')

  const load = () => {
    api.get(`/events/${id}`).then(({ data }) => setEvent(data))
    api.get(`/events/${id}/registrations`, { params: { status: status || undefined } })
      .then(({ data }) => setRegistrations(data))
      .catch((err) => setError(errorMessage(err)))
  }

  useEffect(load, [id, status])

  const decide = async (r, decision) => {
    setError('')
    try {
      await api.patch(`/registrations/${r.id}/${decision}`)
      load()
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <Link to="/organizer/events" className="muted">← Mes événements</Link>
          <h1>Inscrits{event ? ` : ${event.title}` : ''}</h1>
          {event && <p className="muted">{event.takenPlaces} place(s) prise(s) sur {event.capacity} · {event.remainingPlaces} restante(s)</p>}
        </div>
        <select value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="">Tous les statuts</option>
          {Object.entries(REGISTRATION_STATUS).map(([k, v]) => <option key={k} value={k}>{v.label}</option>)}
        </select>
      </div>
      {error && <div className="alert alert-error">{error}</div>}
      {registrations.length === 0 ? <div className="empty card">Aucune inscription.</div> : (
        <div className="card table-wrap">
          <table>
            <thead><tr><th>Étudiant</th><th>Email</th><th>Inscrit le</th><th>Statut</th><th></th></tr></thead>
            <tbody>
              {registrations.map((r) => (
                <tr key={r.id}>
                  <td>{r.studentName}</td>
                  <td>{r.studentEmail}</td>
                  <td>{formatDateTime(r.registeredAt)}</td>
                  <td><Badge map={REGISTRATION_STATUS} value={r.status} /></td>
                  <td>
                    {r.status === 'PENDING' && (
                      <div className="actions">
                        <button className="btn btn-sm btn-success" onClick={() => decide(r, 'approve')}>Accepter</button>
                        <button className="btn btn-sm btn-danger" onClick={() => decide(r, 'reject')}>Refuser</button>
                      </div>
                    )}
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
