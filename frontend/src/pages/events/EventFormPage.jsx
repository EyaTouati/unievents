import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import api, { errorMessage } from '../../api/client.js'
import { toInputDateTime } from '../../utils/format.jsx'

const EMPTY = {
  title: '', description: '', imageUrl: '', startDate: '', endDate: '', registrationDeadline: '',
  location: '', type: 'PRESENTIEL', capacity: 30, requiresApproval: false, categoryId: '',
}

/** Formulaire unique : création (/organizer/events/new) et modification (/organizer/events/:id/edit). */
export default function EventFormPage() {
  const { id } = useParams()
  const editing = Boolean(id)
  const navigate = useNavigate()
  const [form, setForm] = useState(EMPTY)
  const [categories, setCategories] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    api.get('/categories').then(({ data }) => setCategories(data))
    if (editing) {
      api.get(`/events/${id}`).then(({ data }) => setForm({
        ...data,
        imageUrl: data.imageUrl || '',
        startDate: toInputDateTime(data.startDate),
        endDate: toInputDateTime(data.endDate),
        registrationDeadline: toInputDateTime(data.registrationDeadline),
      }))
    }
  }, [id, editing])

  const change = (e) => {
    const { name, value, type, checked } = e.target
    setForm({ ...form, [name]: type === 'checkbox' ? checked : value })
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    // On n'envoie que les champs attendus par EventRequest
    const body = {
      title: form.title,
      description: form.description,
      imageUrl: form.imageUrl || null,
      startDate: form.startDate,
      endDate: form.endDate,
      registrationDeadline: form.registrationDeadline,
      location: form.location,
      type: form.type,
      capacity: Number(form.capacity),
      requiresApproval: form.requiresApproval,
      categoryId: Number(form.categoryId),
    }
    try {
      if (editing) {
        await api.put(`/events/${id}`, body)
      } else {
        await api.post('/events', body)
      }
      navigate('/organizer/events')
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  return (
    <div className="card" style={{ maxWidth: 780, margin: '0 auto' }}>
      <h1>{editing ? "Modifier l'événement" : 'Nouvel événement'}</h1>
      <p className="muted">{editing ? 'Les inscrits seront prévenus si la date ou le lieu change.' : "L'événement est créé en brouillon : publiez-le ensuite depuis « Mes événements »."}</p>
      {error && <div className="alert alert-error">{error}</div>}
      <form className="form" onSubmit={handleSubmit}>
        <label>Titre<input name="title" value={form.title} onChange={change} required maxLength={150} /></label>
        <label>Description<textarea name="description" value={form.description || ''} onChange={change} /></label>
        <div className="form-row">
          <label>Catégorie
            <select name="categoryId" value={form.categoryId} onChange={change} required>
              <option value="">Choisir…</option>
              {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
            </select>
          </label>
          <label>Type
            <select name="type" value={form.type} onChange={change}>
              <option value="PRESENTIEL">Présentiel</option>
              <option value="EN_LIGNE">En ligne</option>
            </select>
          </label>
          <label>Nombre de places<input type="number" min="1" name="capacity" value={form.capacity} onChange={change} required /></label>
        </div>
        <label>{form.type === 'EN_LIGNE' ? 'Lien de la réunion' : 'Lieu'}
          <input name="location" value={form.location} onChange={change} required />
        </label>
        <div className="form-row">
          <label>Début<input type="datetime-local" name="startDate" value={form.startDate} onChange={change} required /></label>
          <label>Fin<input type="datetime-local" name="endDate" value={form.endDate} onChange={change} required /></label>
          <label>Date limite d'inscription<input type="datetime-local" name="registrationDeadline" value={form.registrationDeadline} onChange={change} required /></label>
        </div>
        <label>Image (URL, facultatif)<input name="imageUrl" value={form.imageUrl} onChange={change} placeholder="https://…" /></label>
        <label className="checkbox">
          <input type="checkbox" name="requiresApproval" checked={form.requiresApproval} onChange={change} />
          Les inscriptions doivent être validées par l'organisateur
        </label>
        <div className="actions">
          <button className="btn btn-primary">{editing ? 'Enregistrer' : "Créer l'événement"}</button>
          <button type="button" className="btn btn-outline" onClick={() => navigate(-1)}>Annuler</button>
        </div>
      </form>
    </div>
  )
}
