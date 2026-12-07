import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import api from '../api/client.js'
import { Icon } from '../utils/format.jsx'

/** Cloche dans la barre de navigation, avec le nombre de notifications non lues. */
export default function NotificationBell() {
  const [count, setCount] = useState(0)
  const location = useLocation()

  useEffect(() => {
    const refresh = () => api.get('/notifications/me/unread-count')
      .then(({ data }) => setCount(data.count))
      .catch(() => {})
    refresh()
    const timer = setInterval(refresh, 30000)   // toutes les 30 secondes
    return () => clearInterval(timer)
  }, [location.pathname])

  return (
    <Link to="/notifications" className="icon-btn" title="Notifications"
      aria-label={count > 0 ? `${count} notification(s) non lue(s)` : 'Notifications'}>
      <Icon name="bell" size={20} />
      {count > 0 && <span className="bell-count">{count}</span>}
    </Link>
  )
}
