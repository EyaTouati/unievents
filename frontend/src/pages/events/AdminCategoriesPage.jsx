import { useEffect, useState } from 'react'
import api, { errorMessage } from '../../api/client.js'

export default function AdminCategoriesPage() {
  const [categories, setCategories] = useState([])
  const [form, setForm] = useState({ name: '', description: '' })
  const [editingId, setEditingId] = useState(null)
  const [error, setError] = useState('')

  const load = () => api.get('/categories').then(({ data }) => setCategories(data))
  useEffect(() => { load() }, [])

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      if (editingId) await api.put(`/categories/${editingId}`, form)
      else await api.post('/categories', form)
      setForm({ name: '', description: '' })
      setEditingId(null)
      load()
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  const remove = async (c) => {
    if (!window.confirm(`Supprimer la catégorie « ${c.name} » ?`)) return
    try {
      await api.delete(`/categories/${c.id}`)
      load()
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  return (
    <>
      <h1>Catégories</h1>
      <p className="muted">Une catégorie utilisée par des événements ne peut pas être supprimée.</p>
      {error && <div className="alert alert-error">{error}</div>}
      <form className="card form" onSubmit={handleSubmit} style={{ marginBottom: 20 }}>
        <div className="form-row">
          <label>Nom<input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} required /></label>
          <label>Description<input value={form.description || ''} onChange={(e) => setForm({ ...form, description: e.target.value })} /></label>
        </div>
        <div className="actions">
          <button className="btn btn-primary">{editingId ? 'Enregistrer' : 'Ajouter'}</button>
          {editingId && <button type="button" className="btn btn-outline" onClick={() => { setEditingId(null); setForm({ name: '', description: '' }) }}>Annuler</button>}
        </div>
      </form>
      <div className="card table-wrap">
        <table>
          <thead><tr><th>Nom</th><th>Description</th><th></th></tr></thead>
          <tbody>
            {categories.map((c) => (
              <tr key={c.id}>
                <td><b>{c.name}</b></td>
                <td>{c.description}</td>
                <td>
                  <div className="actions">
                    <button className="btn btn-sm btn-outline" onClick={() => { setEditingId(c.id); setForm({ name: c.name, description: c.description }) }}>Modifier</button>
                    <button className="btn btn-sm btn-danger" onClick={() => remove(c)}>Supprimer</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
