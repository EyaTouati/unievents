import { useEffect, useState } from 'react'
import api, { errorMessage } from '../../api/client.js'
import { useAuth } from '../../context/AuthContext.jsx'
import { formatDate } from '../../utils/format.jsx'

export default function ProfilePage() {
  const { user, updateUser } = useAuth()
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', newPassword: '' })
  const [message, setMessage] = useState(null)

  useEffect(() => {
    api.get('/users/me').then(({ data }) =>
      setForm({ firstName: data.firstName, lastName: data.lastName, email: data.email, newPassword: '' }))
  }, [])

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      const { data } = await api.put('/users/me', form)
      updateUser(data)
      setForm({ ...form, newPassword: '' })
      setMessage({ type: 'success', text: 'Profil mis à jour' })
    } catch (err) {
      setMessage({ type: 'error', text: errorMessage(err) })
    }
  }

  return (
    <div className="card auth-box">
      <h1>Mon profil</h1>
      <p className="muted">Rôle : {user.role} · membre depuis le {formatDate(user.createdAt)}</p>
      {message && <div className={`alert alert-${message.type}`}>{message.text}</div>}
      <form className="form" onSubmit={handleSubmit}>
        <div className="form-row">
          <label>Prénom<input name="firstName" value={form.firstName} onChange={change} required /></label>
          <label>Nom<input name="lastName" value={form.lastName} onChange={change} required /></label>
        </div>
        <label>Email<input type="email" name="email" value={form.email} onChange={change} required /></label>
        <label>Nouveau mot de passe (laisser vide pour ne pas changer)
          <input type="password" name="newPassword" value={form.newPassword} onChange={change} />
        </label>
        <button className="btn btn-primary btn-block">Enregistrer</button>
      </form>
    </div>
  )
}
