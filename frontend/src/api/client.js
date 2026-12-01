import axios from 'axios'

/**
 * Client unique pour appeler l'API Spring Boot.
 * Ajoute automatiquement ?userId=... (l'utilisateur connecté) à chaque requête.
 * Quand le backend passera à JWT, on remplacera ce paramètre par un en-tête Authorization.
 */
const api = axios.create({ baseURL: 'http://localhost:8080/api' })

api.interceptors.request.use((config) => {
  const saved = localStorage.getItem('unievents-user')
  if (saved) {
    const user = JSON.parse(saved)
    config.params = { userId: user.id, ...(config.params || {}) }
  }
  return config
})

/** Message lisible à partir d'une erreur renvoyée par le GlobalExceptionHandler. */
export function errorMessage(err) {
  if (err.response?.data?.message) return err.response.data.message
  if (err.response) return `Erreur ${err.response.status}`
  return "Impossible de joindre le serveur (le backend est-il lancé ?)"
}

export default api
