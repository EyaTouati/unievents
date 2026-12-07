import { useEffect, useMemo, useState } from 'react'
import api, { errorMessage } from '../../api/client.js'
import EventCard from '../../components/EventCard.jsx'
import { Icon, categoryColor } from '../../utils/format.jsx'

export default function EventsPage() {
  const [events, setEvents] = useState([])
  const [upcoming, setUpcoming] = useState([])     // tous les événements publiés, pour la semaine
  const [categories, setCategories] = useState([])
  const [filters, setFilters] = useState({ title: '', categoryId: '', type: '', from: '', sort: 'asc' })
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/categories').then(({ data }) => setCategories(data))
    api.get('/events').then(({ data }) => setUpcoming(data)).catch(() => {})
  }, [])

  // On relance la recherche à chaque changement de filtre
  useEffect(() => {
    const params = {}
    Object.entries(filters).forEach(([k, v]) => { if (v) params[k] = v })
    api.get('/events', { params })
      .then(({ data }) => { setEvents(data); setError('') })
      .catch((err) => setError(errorMessage(err)))
  }, [filters])

  const change = (e) => setFilters({ ...filters, [e.target.name]: e.target.value })
  const pickCategory = (id) => setFilters({ ...filters, categoryId: id === filters.categoryId ? '' : id })

  // Les 7 prochains jours, avec le nombre d'événements de chaque jour
  const week = useMemo(() => {
    const days = []
    const today = new Date()
    for (let i = 0; i < 7; i++) {
      const d = new Date(today.getFullYear(), today.getMonth(), today.getDate() + i)
      const count = upcoming.filter((e) => new Date(e.startDate).toDateString() === d.toDateString()).length
      days.push({ d, count })
    }
    return days
  }, [upcoming])
  const thisWeek = week.reduce((sum, day) => sum + day.count, 0)
  const filtered = Object.entries(filters).some(([k, v]) => k !== 'sort' && v)

  return (
    <>
      <section className="hero">
        <div>
          <h1>Ce qui se passe sur le campus</h1>
          <p>Conférences, ateliers, tournois et soirées des clubs. Trouvez un événement et réservez votre place en un clic.</p>
        </div>
        <div className="hero-count">
          <b>{thisWeek === 0 ? 'Rien de prévu cette semaine' : `${thisWeek} événement${thisWeek > 1 ? 's' : ''} cette semaine`}</b>
          <div className="week-strip">
            {week.map(({ d, count }) => (
              <span key={d.toISOString()} className={count > 0 ? 'busy' : ''}
                title={`${d.toLocaleDateString('fr-FR', { weekday: 'long', day: 'numeric', month: 'long' })} : ${count} événement(s)`}>
                {d.toLocaleDateString('fr-FR', { weekday: 'short' }).replace('.', '')}<br /><b>{d.getDate()}</b>
              </span>
            ))}
          </div>
        </div>
      </section>

      <div className="searchbar">
        <Icon name="search" size={20} />
        <input name="title" placeholder="Rechercher par titre : hackathon, football…" value={filters.title} onChange={change}
          aria-label="Rechercher un événement" />
        <select name="type" value={filters.type} onChange={change} aria-label="Type">
          <option value="">Présentiel et en ligne</option>
          <option value="PRESENTIEL">Présentiel</option>
          <option value="EN_LIGNE">En ligne</option>
        </select>
        <input type="date" name="from" value={filters.from} onChange={change} aria-label="À partir du" title="À partir du" />
        <select name="sort" value={filters.sort} onChange={change} aria-label="Ordre">
          <option value="asc">Les plus proches</option>
          <option value="desc">Les plus lointains</option>
        </select>
      </div>

      <div className="chips" role="group" aria-label="Catégories">
        <button className="chip all" aria-pressed={!filters.categoryId} onClick={() => pickCategory('')}>Toutes</button>
        {categories.map((c) => (
          <button key={c.id} className="chip" style={{ '--c': categoryColor(c.name) }}
            aria-pressed={String(c.id) === String(filters.categoryId)} onClick={() => pickCategory(String(c.id))}>
            {c.name}
          </button>
        ))}
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {filtered && !error && events.length > 0 && (
        <p className="results-meta">{events.length} résultat{events.length > 1 ? 's' : ''}</p>
      )}
      {events.length === 0 && !error && (
        <div className="empty">
          <b>Aucun événement ne correspond</b>
          Essayez une autre catégorie ou effacez la recherche.
        </div>
      )}
      <div className="grid">
        {events.map((e, i) => <EventCard key={e.id} event={e} index={i} />)}
      </div>
    </>
  )
}
