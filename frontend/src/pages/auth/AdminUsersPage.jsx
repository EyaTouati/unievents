import { useEffect, useState } from 'react'
import api, { errorMessage } from '../../api/client.js'
import { useAuth } from '../../context/AuthContext.jsx'
import { formatDate } from '../../utils/format.jsx'

const ROLES = ['STUDENT', 'ORGANIZER', 'ADMIN']
const ROLE_LABELS = { STUDENT: 'Étudiant', ORGANIZER: 'Organisateur', ADMIN: 'Administrateur' }

export default function AdminUsersPage() {
  const { user: me } = useAuth()
  const [users, setUsers] = useState([])
  const [roleFilter, setRoleFilter] = useState('')
  const [error, setError] = useState('')

  const load = () => {
    api.get('/users', { params: { role: roleFilter || undefined } })
      .then(({ data }) => setUsers(data))
      .catch((err) => setError(errorMessage(err)))
  }

  useEffect(load, [roleFilter])

  const changeRole = async (id, role) => {
    try {
      await api.patch(`/users/${id}/role`, { role })
      load()
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  const toggleActive = async (u) => {
    try {
      await api.patch(`/users/${u.id}/active`, { active: !u.active })
      load()
    } catch (err) {
      setError(errorMessage(err))
    }
  }

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Utilisateurs</h1>
          <p className="muted">{users.length} compte(s)</p>
        </div>
        <select value={roleFilter} onChange={(e) => setRoleFilter(e.target.value)}>
          <option value="">Tous les rôles</option>
          {ROLES.map((r) => <option key={r} value={r}>{ROLE_LABELS[r]}</option>)}
        </select>
      </div>
      {error && <div className="alert alert-error">{error}</div>}
      <div className="card table-wrap">
        <table>
          <thead>
            <tr><th>Nom</th><th>Email</th><th>Rôle</th><th>Inscrit le</th><th>Statut</th><th></th></tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id}>
                <td>{u.firstName} {u.lastName}</td>
                <td>{u.email}</td>
                <td>
                  <select value={u.role} disabled={u.id === me.id} onChange={(e) => changeRole(u.id, e.target.value)}>
                    {ROLES.map((r) => <option key={r} value={r}>{ROLE_LABELS[r]}</option>)}
                  </select>
                </td>
                <td>{formatDate(u.createdAt)}</td>
                <td>{u.active ? <span className="badge badge-green">Actif</span> : <span className="badge badge-red">Désactivé</span>}</td>
                <td>
                  {u.id !== me.id && (
                    <button className={`btn btn-sm ${u.active ? 'btn-danger' : 'btn-outline'}`} onClick={() => toggleActive(u)}>
                      {u.active ? 'Désactiver' : 'Réactiver'}
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </>
  )
}
