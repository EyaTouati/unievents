import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import api, { errorMessage } from '../api/client.js'
import { useAuth } from '../context/AuthContext.jsx'
import { Badge, REGISTRATION_STATUS } from '../utils/format.jsx'

/** Bloc d'inscription affiché sur la page détail d'un événement. */
export default function RegisterButton({ event, onChange }) {
  const { user } = useAuth()
  const [registration, setRegistration] = useState(null)
  const [message, setMessage] = useState(null)

  const loadMine = () => {
    if (user?.role !== 'STUDENT') return
    api.get('/registrations/me').then(({ data }) =>
      setRegistration(data.find((r) => r.eventId === event.id) || null))
  }

  useEffect(loadMine, [event.id, user])

  if (!user) return <Link to="/login" className="btn btn-primary btn-lg btn-block">Se connecter pour s'inscrire</Link>
  if (user.role !== 'STUDENT') return <p className="muted">Seuls les étudiants peuvent s'inscrire.</p>

  const active = registration && (registration.status === 'PENDING' || registration.status === 'CONFIRMED')
  const closed = event.status !== 'PUBLISHED' || new Date(event.registrationDeadline) < new Date()

  const register = async () => {
    setMessage(null)
    try {
      const { data } = await api.post(`/events/${event.id}/registrations`)
      setMessage({ type: 'success', text: data.status === 'PENDING'
        ? "Demande envoyée : l'organisateur doit la valider."
        : 'Inscription confirmée !' })
      loadMine()
      onChange?.()
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) })
    }
  }

  const cancel = async () => {
    if (!window.confirm('Annuler votre inscription ?')) return
    try {
      await api.patch(`/registrations/${registration.id}/cancel`)
      setMessage({ type: 'success', text: 'Inscription annulée.' })
      loadMine()
      onChange?.()
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) })
    }
  }

  return (
    <div>
      {message && <div className={`alert alert-${message.type}`}>{message.text}</div>}
      {registration && (
        <p>Votre inscription : <Badge map={REGISTRATION_STATUS} value={registration.status} /></p>
      )}
      {active ? (
        <button className="btn btn-danger btn-lg btn-block" onClick={cancel}>Annuler mon inscription</button>
      ) : (
        <button className="btn btn-primary btn-lg btn-block" onClick={register}
          disabled={closed || event.remainingPlaces === 0 || registration?.status === 'REJECTED'}>
          {closed ? 'Inscriptions fermées'
            : event.remainingPlaces === 0 ? 'Complet'
            : event.requiresApproval ? 'Demander à participer' : "S'inscrire"}
        </button>
      )}
    </div>
  )
}
