import { createContext, useContext, useState } from 'react'

const AuthContext = createContext(null)

/** Garde l'utilisateur connecté en mémoire et dans le localStorage. */
export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('unievents-user')
    return saved ? JSON.parse(saved) : null
  })

  const login = (u) => {
    localStorage.setItem('unievents-user', JSON.stringify(u))
    setUser(u)
  }

  const logout = () => {
    localStorage.removeItem('unievents-user')
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, login, logout, updateUser: login }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)
