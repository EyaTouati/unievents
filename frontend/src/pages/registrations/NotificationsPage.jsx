import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api from '../../api/client.js'
import { formatDateTime } from '../../utils/format.jsx'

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
          <p className="muted">{unread} non lue(s)</p>
        </div>
        {unread > 0 && <button className="btn btn-outline" onClick={markAll}>Tout marquer comme lu</button>}
      </div>
      <div className="card">
        {notifications.length === 0 && <div className="empty">Aucune notification.</div>}
        {notifications.map((n) => (
          <div key={n.id} className={`notif ${n.read ? '' : 'unread'}`}>
            <div className="notif-body">
              <div>{n.message}</div>
              <div className="muted" style={{ fontWeight: 400, fontSize: '0.85rem' }}>
                {formatDateTime(n.createdAt)}
                {n.eventId && <> · <Link to={`/events/${n.eventId}`}>Voir l'événement</Link></>}
              </div>
            </div>
            {!n.read && <button className="btn btn-sm btn-ghost" onClick={() => markRead(n)}>Marquer comme lu</button>}
          </div>
        ))}
      </div>
    </>
  )
}
