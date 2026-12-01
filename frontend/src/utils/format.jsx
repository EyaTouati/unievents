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
