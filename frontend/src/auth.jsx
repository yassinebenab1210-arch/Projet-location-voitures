import { createContext, useContext, useEffect, useState } from 'react'
import { api, tokenStore, setUnauthorizedHandler } from './api'

const AuthCtx = createContext(null)
export const useAuth = () => useContext(AuthCtx)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  const logout = () => { tokenStore.clear(); setUser(null) }

  useEffect(() => {
    setUnauthorizedHandler(logout)
    // au démarrage : si un jeton existe, on vérifie qu'il est encore valide
    if (!tokenStore.get()) { setLoading(false); return }
    api.get('/auth/me').then(setUser).catch(logout).finally(() => setLoading(false))
  }, [])

  const login = async (email, motDePasse) => {
    const res = await api.post('/auth/login', { email, motDePasse })
    tokenStore.set(res.token)
    setUser(res)
  }

  const isAdmin = user?.role === 'ADMIN'

  return <AuthCtx.Provider value={{ user, loading, login, logout, isAdmin }}>{children}</AuthCtx.Provider>
}
