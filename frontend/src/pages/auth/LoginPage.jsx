import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import api, { errorMessage } from '../../api/client.js'
import { useAuth } from '../../context/AuthContext.jsx'
import AuthSide from '../../components/AuthSide.jsx'

const DEMO_ACCOUNTS = [
  { email: 'admin@unievents.tn', name: 'Admin', initials: 'AP', role: 'Administrateur' },
  { email: 'club.info@unievents.tn', name: 'Sami', initials: 'SB', role: 'Organisateur' },
  { email: 'amira@etud.tn', name: 'Amira', initials: 'AB', role: 'Étudiante' },
]

export default function LoginPage() {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const { login } = useAuth()
  const navigate = useNavigate()

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError('')
    setLoading(true)
    try {
      const { data } = await api.post('/auth/login', { email, password })
      login(data)
      navigate('/dashboard')
    } catch (err) {
      setError(errorMessage(err))
    } finally {
      setLoading(false)
    }
  }

  // Remplit le formulaire avec un compte de démonstration
  const fillDemo = (account) => {
    setEmail(account.email)
    setPassword('password123')
  }

  return (
    <div className="auth">
      <AuthSide title="Toute la vie du campus au même endroit"
        text="Inscrivez-vous aux événements, suivez vos demandes et recevez les nouvelles des clubs." />
      <div className="auth-main">
        <h1>Connexion</h1>
        <p className="muted">Heureux de vous revoir.</p>
        {error && <div className="alert alert-error">{error}</div>}
        <form className="form" onSubmit={handleSubmit}>
          <label>Email
            <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="prenom@etud.tn" required />
          </label>
          <label>Mot de passe
            <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          </label>
          <button className="btn btn-primary btn-lg btn-block" disabled={loading}>
            {loading ? 'Connexion…' : 'Se connecter'}
          </button>
        </form>
        <p className="auth-foot">Pas encore de compte ? <Link to="/register">Créer un compte étudiant</Link></p>
        <div className="demo">
          <p>Comptes de démonstration : cliquez pour remplir le formulaire.</p>
          <div className="demo-list">
            {DEMO_ACCOUNTS.map((a) => (
              <button key={a.email} type="button" onClick={() => fillDemo(a)} title={a.email}>
                <span className="avatar">{a.initials}</span>{a.name}, {a.role.toLowerCase()}
              </button>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}
