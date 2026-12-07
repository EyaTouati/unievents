import { categoryColor } from '../utils/format.jsx'

/** Panneau de gauche des pages de connexion et d'inscription. */
export default function AuthSide({ title, text }) {
  const tickets = [
    { day: '14', label: 'Hackathon IA 24h', cat: 'Conférence' },
    { day: '07', label: 'Atelier Spring Boot', cat: 'Atelier' },
    { day: '21', label: 'Tournoi inter-classes', cat: 'Sport' },
  ]
  return (
    <div className="auth-side">
      <div>
        <h2>{title}</h2>
        <p>{text}</p>
      </div>
      <div className="auth-tickets" aria-hidden="true">
        {tickets.map((t) => (
          <div key={t.label} className="mini-ticket" style={{ '--c': categoryColor(t.cat) }}>
            <b>{t.day}</b><span>{t.label}</span>
          </div>
        ))}
      </div>
      <p>UniEvents, la plateforme des événements universitaires.</p>
    </div>
  )
}
