import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import api, { errorMessage } from '../../api/client.js'
import { useAuth } from '../../context/AuthContext.jsx'
import RegisterButton from '../../components/RegisterButton.jsx'
import { Badge, EVENT_STATUS, EVENT_TYPE, formatDateTime } from '../../utils/format.jsx'

export default function EventDetailPage() {
  const { id } = useParams()
  const { user } = useAuth()
  const [event, setEvent] = useState(null)
  const [error, setError] = useState('')

  const load = () => {
    api.get(`/events/${id}`)
      .then(({ data }) => setEvent(data))
      .catch((err) => setError(errorMessage(err)))
  }

  useEffect(load, [id])

  if (error) return <div className="alert alert-error">{error}</div>
  if (!event) return <p className="muted">Chargement…</p>

  const isManager = user && (user.role === 'ADMIN' || user.id === event.organizerId)
  const cover = event.imageUrl ? { backgroundImage: `url(${event.imageUrl})` } : {}

  return (
    <div className="detail">
      <div>
        <div className="detail-cover" style={cover} />
        <div className="actions" style={{ marginBottom: 8 }}>
          <Badge map={EVENT_STATUS} value={event.status} />
          <span className="badge badge-blue">{event.categoryName}</span>
          <span className="badge">{EVENT_TYPE[event.type]}</span>
        </div>
        <h1>{event.title}</h1>
        <p className="muted">Organisé par {event.organizerName}</p>
        <p className="description">{event.description}</p>
      </div>

      <aside className="card">
        <div className="info-list">
          <div><span className="muted">Début</span><b>{formatDateTime(event.startDate)}</b></div>
          <div><span className="muted">Fin</span><b>{formatDateTime(event.endDate)}</b></div>
          <div><span className="muted">Inscriptions jusqu'au</span><b>{formatDateTime(event.registrationDeadline)}</b></div>
          <div><span className="muted">Lieu</span><b>{event.location}</b></div>
          <div><span className="muted">Places</span><b>{event.remainingPlaces} / {event.capacity}</b></div>
          {event.requiresApproval && <div><span className="muted">Validation</span><b>Sur demande</b></div>}
        </div>

        {isManager ? (
          <div className="actions">
            <Link className="btn btn-outline" to={`/organizer/events/${event.id}/edit`}>Modifier</Link>
            <Link className="btn btn-primary" to={`/organizer/events/${event.id}/registrations`}>Voir les inscrits</Link>
          </div>
        ) : (
          <RegisterButton event={event} onChange={load} />
        )}
      </aside>
    </div>
  )
}
