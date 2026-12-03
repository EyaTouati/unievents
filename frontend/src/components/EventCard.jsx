import { Link } from 'react-router-dom'
import { formatDateTime, EVENT_TYPE } from '../utils/format.jsx'

/** Carte d'un événement dans la liste. */
export default function EventCard({ event }) {
  const full = event.remainingPlaces === 0
  const cover = event.imageUrl ? { backgroundImage: `url(${event.imageUrl})` } : {}
  return (
    <Link to={`/events/${event.id}`} className="card event-card">
      <div className="event-cover" style={cover}>
        <span className="badge badge-white">{event.categoryName}</span>
        <span className="badge badge-white">{EVENT_TYPE[event.type]}</span>
      </div>
      <div className="event-body">
        <h3>{event.title}</h3>
        <div className="event-meta">📅 {formatDateTime(event.startDate)}</div>
        <div className="event-meta">📍 {event.location}</div>
        <div className="event-meta">Par {event.organizerName}</div>
        <div className={`places ${full ? 'full' : ''}`}>
          {full ? 'Complet' : `${event.remainingPlaces} place(s) restante(s) sur ${event.capacity}`}
        </div>
      </div>
    </Link>
  )
}
