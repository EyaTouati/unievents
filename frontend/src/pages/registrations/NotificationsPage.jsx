import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../../api/client.js'
import { Icon, formatDateTime } from '../../utils/format.jsx'

export default function NotificationsPage() {
  const [notifications, setNotifications] = useState([])

  const load = () => api.get('/notifications/me').then(({ data }) => setNotifications(data))
  useEffect(() => { load() }, [])

  const markRead = async (n) => {
    await api.patch(`/notifications/${n.id}/read`)
    load()
  }

  const markAll = async () => {
    await api.patch('/notifications/me/read-all')
    load()
  }

  const unread = notifications.filter((n) => !n.read).length

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Notifications</h1>
          <p>{unread === 0 ? 'Tout est lu.' : `${unread} non lue${unread > 1 ? 's' : ''}`}</p>
        </div>
        {unread > 0 && <button className="btn btn-outline" onClick={markAll}>Tout marquer comme lu</button>}
      </div>
      <div className="card notif-list" style={{ padding: 0 }}>
        {notifications.length === 0 && <div className="empty"><b>Tout est calme</b>Vous serez prévenu ici des réponses à vos demandes et des changements d'événements.</div>}
        {notifications.map((n) => (
          <div key={n.id} className={`notif ${n.read ? '' : 'unread'}`}>
            <span className="notif-dot"><Icon name={notifIcon(n.type)} size={18} /></span>
            <div className="notif-body">
              <div className="msg">{n.message}</div>
              <div className="when">
                <span>{formatDateTime(n.createdAt)}</span>
                {n.eventId && <Link to={`/events/${n.eventId}`}>Voir l'événement</Link>}
              </div>
            </div>
            {!n.read && <button className="btn btn-sm btn-ghost" onClick={() => markRead(n)}>Marquer comme lu</button>}
          </div>
        ))}
      </div>
    </>
  )
}

function notifIcon(type) {
  if (type === 'REGISTRATION_CONFIRMED') return 'check'
  if (type === 'EVENT_REMINDER') return 'clock'
  if (type?.startsWith('EVENT')) return 'calendar'
  return 'bell'
}
