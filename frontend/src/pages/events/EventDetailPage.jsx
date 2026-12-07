import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import api, { errorMessage } from '../../api/client.js'
import { useAuth } from '../../context/AuthContext.jsx'
import RegisterButton from '../../components/RegisterButton.jsx'
import { Badge, EVENT_STATUS, EVENT_TYPE, Icon, categoryColor, dateParts, formatDateTime } from '../../utils/format.jsx'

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
  const color = categoryColor(event.categoryName)
  const d = dateParts(event.startDate)
  const full = event.remainingPlaces === 0
  const taken = event.capacity ? Math.round((event.takenPlaces / event.capacity) * 100) : 0

  return (
    <div style={{ '--c': color }}>
      <Link to="/" className="back-link">Tous les événements</Link>

      <section className={`event-hero ${event.imageUrl ? 'photo' : 'pattern'}`}
        style={{ '--c': color, ...(event.imageUrl ? { backgroundImage: `url(${event.imageUrl})` } : {}) }}>
        <div className="tags">
          <span className="tag-light">{event.categoryName}</span>
          <span className="tag-light">
            <Icon name={event.type === 'EN_LIGNE' ? 'screen' : 'pin'} size={14} />{EVENT_TYPE[event.type]}
          </span>
          {event.status !== 'PUBLISHED' && <Badge map={EVENT_STATUS} value={event.status} />}
        </div>
        <h1>{event.title}</h1>
        <p>Organisé par {event.organizerName}</p>
      </section>

      <div className="detail">
        <div>
          <h2>À propos</h2>
          <p className="description">{event.description || 'Pas de description pour cet événement.'}</p>
          <div className="facts">
            <div className="fact"><Icon name="calendar" /><div><small>Début</small><b>{formatDateTime(event.startDate)}</b></div></div>
            <div className="fact"><Icon name="clock" /><div><small>Fin</small><b>{formatDateTime(event.endDate)}</b></div></div>
            <div className="fact"><Icon name={event.type === 'EN_LIGNE' ? 'screen' : 'pin'} /><div><small>Lieu</small><b>{event.location}</b></div></div>
            <div className="fact"><Icon name="ticket" /><div><small>Inscriptions jusqu'au</small><b>{formatDateTime(event.registrationDeadline)}</b></div></div>
          </div>
        </div>

        <aside className="pass" style={{ '--c': color }}>
          <div className="pass-head">
            <div className="big">{d.day} {d.month}</div>
            <div className="sub">{d.weekday} à {d.time}</div>
            <div className={`seats ${full ? 'full' : ''}`}>
              <div className="seats-bar"><i style={{ width: `${taken}%` }} /></div>
              <div className="seats-text">
                <b>{full ? 'Complet' : `${event.remainingPlaces} place${event.remainingPlaces > 1 ? 's' : ''} libre${event.remainingPlaces > 1 ? 's' : ''}`}</b>
                <span>{event.takenPlaces} / {event.capacity} inscrits</span>
              </div>
            </div>
          </div>
          <div className="ticket-perf" />
          <div className="pass-body">
            {event.requiresApproval && (
              <p className="muted" style={{ marginTop: 0 }}>Les places sont attribuées par l'organisateur après examen des demandes.</p>
            )}
            {isManager ? (
              <div className="actions">
                <Link className="btn btn-primary" to={`/organizer/events/${event.id}/registrations`}>Voir les inscrits</Link>
                <Link className="btn btn-outline" to={`/organizer/events/${event.id}/edit`}>Modifier</Link>
              </div>
            ) : (
              <RegisterButton event={event} onChange={load} />
            )}
          </div>
        </aside>
      </div>
    </div>
  )
}
