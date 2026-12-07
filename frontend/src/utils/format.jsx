/** Fonctions d'affichage partagées par toutes les pages. */

export function formatDateTime(value) {
  if (!value) return '—'
  return new Date(value).toLocaleString('fr-FR', {
    weekday: 'short', day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit',
  })
}

export function formatDate(value) {
  if (!value) return '—'
  return new Date(value).toLocaleDateString('fr-FR', { day: '2-digit', month: 'short', year: 'numeric' })
}

/** Valeur pour un <input type="datetime-local"> à partir d'une date ISO du backend. */
export function toInputDateTime(value) {
  return value ? value.slice(0, 16) : ''
}

export const EVENT_STATUS = {
  DRAFT: { label: 'Brouillon', className: 'badge-grey' },
  PUBLISHED: { label: 'Publié', className: 'badge-green' },
  CANCELLED: { label: 'Annulé', className: 'badge-red' },
  COMPLETED: { label: 'Terminé', className: 'badge-blue' },
}

export const REGISTRATION_STATUS = {
  PENDING: { label: 'En attente', className: 'badge-orange' },
  CONFIRMED: { label: 'Confirmée', className: 'badge-green' },
  REJECTED: { label: 'Refusée', className: 'badge-red' },
  CANCELLED: { label: 'Annulée', className: 'badge-grey' },
}

export const EVENT_TYPE = { PRESENTIEL: 'Présentiel', EN_LIGNE: 'En ligne' }

/** Petite étiquette colorée : <Badge map={EVENT_STATUS} value={event.status} /> */
export function Badge({ map, value }) {
  const item = map[value] || { label: value, className: 'badge-grey' }
  return <span className={`badge ${item.className}`}>{item.label}</span>
}

/** Couleur propre à chaque catégorie : elle teinte les billets, les badges et les graphiques. */
const CATEGORY_COLORS = {
  'Conférence': '#4B4FD8',
  'Atelier': '#0E8A7A',
  'Sport': '#D9443A',
  'Culture': '#9B47C2',
  'Carrière': '#C27C00',
}
const FALLBACK_COLORS = ['#2F6FDB', '#0E8A7A', '#9B47C2', '#C27C00', '#D9443A', '#4B4FD8']

export function categoryColor(name = '') {
  if (CATEGORY_COLORS[name]) return CATEGORY_COLORS[name]
  let h = 0
  for (const ch of name) h = (h * 31 + ch.charCodeAt(0)) % 997
  return FALLBACK_COLORS[h % FALLBACK_COLORS.length]
}

/** Jour, mois et heure séparés, pour le talon des billets. */
export function dateParts(value) {
  const d = new Date(value)
  return {
    day: d.toLocaleDateString('fr-FR', { day: '2-digit' }),
    month: d.toLocaleDateString('fr-FR', { month: 'short' }).replace('.', ''),
    weekday: d.toLocaleDateString('fr-FR', { weekday: 'long' }),
    time: d.toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' }),
  }
}

export function initials(firstName = '', lastName = '') {
  return ((firstName[0] || '') + (lastName[0] || '')).toUpperCase() || '?'
}

/** Petites icônes en SVG (trait), pour ne pas dépendre des emojis. */
const ICONS = {
  calendar: <><rect x="3" y="5" width="18" height="16" rx="2" /><path d="M3 10h18M8 3v4M16 3v4" /></>,
  pin: <><path d="M12 21s-7-6.2-7-11.5A7 7 0 0 1 19 9.5C19 14.8 12 21 12 21Z" /><circle cx="12" cy="9.5" r="2.5" /></>,
  user: <><circle cx="12" cy="8" r="4" /><path d="M4 21c1.5-4 4.5-6 8-6s6.5 2 8 6" /></>,
  clock: <><circle cx="12" cy="12" r="9" /><path d="M12 7v5l3 2" /></>,
  bell: <><path d="M6 9a6 6 0 1 1 12 0c0 6 2.5 7.5 2.5 7.5h-17S6 15 6 9Z" /><path d="M10 20a2 2 0 0 0 4 0" /></>,
  search: <><circle cx="11" cy="11" r="7" /><path d="m20 20-3.5-3.5" /></>,
  logout: <><path d="M15 4h3a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2h-3" /><path d="M10 17l-5-5 5-5M5 12h11" /></>,
  screen: <><rect x="3" y="4" width="18" height="12" rx="2" /><path d="M8 20h8M12 16v4" /></>,
  ticket: <><path d="M3 8a2 2 0 0 0 0 4v0a2 2 0 0 1 0 4v2h18v-2a2 2 0 0 1 0-4v0a2 2 0 0 0 0-4V6H3Z" /><path d="M14 6v12" strokeDasharray="2 2" /></>,
  plus: <path d="M12 5v14M5 12h14" />,
  check: <path d="m5 12.5 4.5 4.5L19 7" />,
}

export function Icon({ name, size = 18 }) {
  return (
    <svg className="icon" width={size} height={size} viewBox="0 0 24 24" fill="none" stroke="currentColor"
      strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      {ICONS[name]}
    </svg>
  )
}
