import { useEffect, useState } from 'react'
import api, { errorMessage } from '../../api/client.js'
import EventCard from '../../components/EventCard.jsx'

export default function EventsPage() {
  const [events, setEvents] = useState([])
  const [categories, setCategories] = useState([])
  const [filters, setFilters] = useState({ title: '', categoryId: '', type: '', from: '', sort: 'asc' })
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/categories').then(({ data }) => setCategories(data))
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

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Événements à venir</h1>
          <p className="muted">Conférences, ateliers, sport et culture sur le campus.</p>
        </div>
      </div>

      <div className="filters">
        <input name="title" placeholder="Rechercher un événement…" value={filters.title} onChange={change} />
        <select name="categoryId" value={filters.categoryId} onChange={change}>
          <option value="">Toutes les catégories</option>
          {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
        </select>
        <select name="type" value={filters.type} onChange={change}>
          <option value="">Tous les types</option>
          <option value="PRESENTIEL">Présentiel</option>
          <option value="EN_LIGNE">En ligne</option>
        </select>
        <input type="date" name="from" value={filters.from} onChange={change} title="À partir du" />
        <select name="sort" value={filters.sort} onChange={change}>
          <option value="asc">Date croissante</option>
          <option value="desc">Date décroissante</option>
        </select>
      </div>

      {error && <div className="alert alert-error">{error}</div>}
      {events.length === 0 && !error && <div className="empty">Aucun événement ne correspond à votre recherche.</div>}
      <div className="grid">
        {events.map((e) => <EventCard key={e.id} event={e} />)}
      </div>
    </>
  )
}
