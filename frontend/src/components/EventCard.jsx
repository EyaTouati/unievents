import { Link } from 'react-router-dom'
import { EVENT_TYPE, Icon, categoryColor, dateParts } from '../utils/format.jsx'

/** Un événement présenté comme un billet : couverture, perforation, talon avec la date. */
export default function EventCard({ event, index = 0 }) {
  const color = categoryColor(event.categoryName)
  const d = dateParts(event.startDate)
  const full = event.remainingPlaces === 0
  const taken = event.capacity ? Math.round((event.takenPlaces / event.capacity) * 100) : 0

  return (
    <Link to={`/events/${event.id}`} className="ticket" style={{ '--c': color, '--i': index }}>
      <div className={`ticket-cover ${event.imageUrl ? 'photo' : 'pattern'}`}
        style={event.imageUrl ? { backgroundImage: `url(${event.imageUrl})` } : undefined}>
        <span className="pill">
          <Icon name={event.type === 'EN_LIGNE' ? 'screen' : 'pin'} size={14} />
          {EVENT_TYPE[event.type]}
        </span>
        <span className="cat">{event.categoryName}</span>
      </div>
      <div className="ticket-perf" />
      <div className="ticket-body">
        <div className="stub">
          <span className="day">{d.day}</span>
          <span className="month">{d.month}</span>
          <span className="time">{d.time}</span>
        </div>
        <div className="ticket-info">
          <h3>{event.title}</h3>
          <div className="meta"><Icon name="pin" size={15} /><span>{event.location}</span></div>
          <div className="meta"><Icon name="user" size={15} /><span>{event.organizerName}</span></div>
          <div className={`seats ${full ? 'full' : ''}`}>
            <div className="seats-bar"><i style={{ width: `${taken}%` }} /></div>
            <div className="seats-text">
              <b>{full ? 'Complet' : `${event.remainingPlaces} place${event.remainingPlaces > 1 ? 's' : ''} libre${event.remainingPlaces > 1 ? 's' : ''}`}</b>
              <span>sur {event.capacity}</span>
            </div>
          </div>
        </div>
      </div>
    </Link>
  )
}
