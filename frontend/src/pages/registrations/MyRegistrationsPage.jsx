import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api, { errorMessage } from '../../api/client.js'
import { Badge, EVENT_STATUS, REGISTRATION_STATUS, formatDateTime } from '../../utils/format.jsx'

export default function MyRegistrationsPage() {
  const [registrations, setRegistrations] = useState([])
  const [history, setHistory] = useState([])
  const [error, setError] = useState('')

  const load = () => {
    api.get('/registrations/me').then(({ data }) => setRegistrations(data)).catch((err) => setError(errorMessage(err)))
    api.get('/registrations/me/history').then(({ data }) => setHistory(data))
  }

  useEffect(load, [])

  const cancel = async (r) => {
    if (!window.confirm(`Annuler votre inscription à « ${r.eventTitle} » ?`)) return
    try {
      await api.patch(`/registrations/${r.id}/cancel`)
      load()
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  const upcoming = registrations.filter((r) => r.eventStatus === 'PUBLISHED' || r.eventStatus === 'DRAFT')

  return (
    <>
      <h1>Mes inscriptions</h1>
      <p className="muted">Vos demandes en cours et votre historique de participation.</p>
      {error && <div className="alert alert-error">{error}</div>}

      <h2>À venir</h2>
      {upcoming.length === 0 ? <div className="empty card">Aucune inscription à venir. <Link to="/">Découvrir les événements</Link></div> : (
        <div className="card table-wrap">
          <table>
            <thead><tr><th>Événement</th><th>Date</th><th>Lieu</th><th>Statut</th><th></th></tr></thead>
            <tbody>
              {upcoming.map((r) => (
                <tr key={r.id}>
                  <td><Link to={`/events/${r.eventId}`}>{r.eventTitle}</Link></td>
                  <td>{formatDateTime(r.eventStartDate)}</td>
                  <td>{r.eventLocation}</td>
                  <td><Badge map={REGISTRATION_STATUS} value={r.status} /></td>
                  <td>{(r.status === 'PENDING' || r.status === 'CONFIRMED') &&
                    <button className="btn btn-sm btn-danger" onClick={() => cancel(r)}>Annuler</button>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <h2>Toutes mes inscriptions</h2>
      <div className="card table-wrap">
        <table>
          <thead><tr><th>Événement</th><th>Date</th><th>Événement</th><th>Mon inscription</th></tr></thead>
          <tbody>
            {registrations.map((r) => (
              <tr key={r.id}>
                <td>{r.eventTitle}</td>
                <td>{formatDateTime(r.eventStartDate)}</td>
                <td><Badge map={EVENT_STATUS} value={r.eventStatus} /></td>
                <td><Badge map={REGISTRATION_STATUS} value={r.status} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <h2>Historique de participation</h2>
      {history.length === 0 ? <p className="muted">Aucune participation à un événement terminé pour l'instant.</p> : (
        <ul>
          {history.map((r) => <li key={r.id}><b>{r.eventTitle}</b> — {formatDateTime(r.eventStartDate)}</li>)}
        </ul>
      )}
    </>
  )
}
