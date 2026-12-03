import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api, { errorMessage } from '../../api/client.js'
import { useAuth } from '../../context/AuthContext.jsx'

export default function RegisterPage() {
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', password: '' })
  const [error, setError] = useState('')
  const { login } = useAuth()
  const navigate = useNavigate()

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value })

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    try {
      const { data } = await api.post('/auth/register', form)
      login(data)                       // connecté directement après l'inscription
      navigate('/')
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  return (
    <div className="card auth-box">
      <h1>Créer un compte étudiant</h1>
      <p className="muted">Les comptes organisateur sont attribués par l'administrateur.</p>
      {error && <div className="alert alert-error">{error}</div>}
      <form className="form" onSubmit={handleSubmit}>
        <div className="form-row">
          <label>Prénom<input name="firstName" value={form.firstName} onChange={change} required /></label>
          <label>Nom<input name="lastName" value={form.lastName} onChange={change} required /></label>
        </div>
        <label>Email<input type="email" name="email" value={form.email} onChange={change} required /></label>
        <label>Mot de passe (6 caractères minimum)
          <input type="password" name="password" value={form.password} onChange={change} minLength={6} required />
        </label>
        <button className="btn btn-primary btn-block">Créer mon compte</button>
      </form>
      <p className="muted">Déjà inscrit ? <Link to="/login">Se connecter</Link></p>
    </div>
  )
}
