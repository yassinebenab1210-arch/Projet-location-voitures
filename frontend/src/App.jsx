import { useState } from 'react'
import { Car, Users, CalendarCheck, FileText, BarChart3, LogOut } from 'lucide-react'
import { useAuth } from './auth'
import { Avatar } from './components/ui'
import Login from './pages/Login'
import Vehicules from './pages/Vehicules'
import Clients from './pages/Clients'
import Reservations from './pages/Reservations'
import Contrats from './pages/Contrats'
import Statistiques from './pages/Statistiques'

const pages = [
  { key: 'vehicules', label: 'Véhicules', icon: Car, Page: Vehicules },
  { key: 'clients', label: 'Clients', icon: Users, Page: Clients },
  { key: 'reservations', label: 'Réservations', icon: CalendarCheck, Page: Reservations },
  { key: 'contrats', label: 'Contrats & Paiements', icon: FileText, Page: Contrats },
  { key: 'stats', label: 'Statistiques', icon: BarChart3, Page: Statistiques, admin: true },
]

export default function App() {
  const { user, loading, logout, isAdmin } = useAuth()
  const [current, setCurrent] = useState('vehicules')

  if (loading) return <div className="splash"><span className="spinner dark" /></div>
  if (!user) return <Login />

  const visibles = pages.filter((p) => !p.admin || isAdmin)
  const { Page } = visibles.find((p) => p.key === current) ?? visibles[0]

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="logo">
          <div className="logo-icon"><Car size={22} /></div>
          <div>
            <strong>RentCar</strong>
            <span>Location de voitures</span>
          </div>
        </div>
        <nav>
          {visibles.map(({ key, label, icon: Icon }) => (
            <button key={key} className={current === key ? 'active' : ''} onClick={() => setCurrent(key)}>
              <Icon size={18} /> {label}
            </button>
          ))}
        </nav>
        <div className="user-box">
          <Avatar name={user.nom} />
          <div>
            <b>{user.nom}</b>
            <span className={`role ${user.role}`}>{user.role === 'ADMIN' ? 'Administrateur' : 'Agent'}</span>
          </div>
          <button className="logout" title="Se déconnecter" onClick={logout}><LogOut size={18} /></button>
        </div>
      </aside>
      <main className="content">
        <Page key={current} />
      </main>
    </div>
  )
}
