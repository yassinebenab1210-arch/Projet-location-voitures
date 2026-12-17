import { useState } from 'react'
import { Car, Mail, Lock, Eye, EyeOff, LogIn, ShieldCheck, CalendarCheck, Wallet } from 'lucide-react'
import { useAuth } from '../auth'

export default function Login() {
  const { login } = useAuth()
  const [email, setEmail] = useState('')
  const [motDePasse, setMotDePasse] = useState('')
  const [show, setShow] = useState(false)
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setError(''); setLoading(true)
    try { await login(email, motDePasse) }
    catch (e) { setError(e.message === 'Failed to fetch' ? 'Serveur injoignable : le backend est-il démarré ?' : e.message) }
    finally { setLoading(false) }
  }

  const demo = (mail, pass) => { setEmail(mail); setMotDePasse(pass); setError('') }

  return (
    <div className="login-page">
      <section className="login-hero">
        <div className="logo">
          <div className="logo-icon"><Car size={22} /></div>
          <div><strong>RentCar</strong><span>Location de voitures</span></div>
        </div>
        <div className="hero-text">
          <h1>Gérez votre agence de location en toute simplicité.</h1>
          <p>Flotte, clients, réservations, contrats et paiements réunis dans un seul espace.</p>
          <ul>
            <li><CalendarCheck size={18} /> Réservations et contrats en quelques clics</li>
            <li><Wallet size={18} /> Suivi des paiements en temps réel</li>
            <li><ShieldCheck size={18} /> Accès sécurisé par rôle (admin / agent)</li>
          </ul>
        </div>
        <div className="hero-car"><Car size={220} strokeWidth={0.8} /></div>
      </section>

      <section className="login-form-side">
        <form className="login-card" onSubmit={submit}>
          <h2>Connexion</h2>
          <p className="muted">Connectez-vous pour accéder à votre espace.</p>

          <label className="field">
            <span>Email</span>
            <div className="input-icon">
              <Mail size={17} />
              <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="vous@rentcar.tn" autoFocus required />
            </div>
          </label>

          <label className="field">
            <span>Mot de passe</span>
            <div className="input-icon">
              <Lock size={17} />
              <input type={show ? 'text' : 'password'} value={motDePasse} onChange={(e) => setMotDePasse(e.target.value)} placeholder="••••••••" required />
              <button type="button" className="eye" onClick={() => setShow(!show)} title={show ? 'Masquer' : 'Afficher'}>
                {show ? <EyeOff size={17} /> : <Eye size={17} />}
              </button>
            </div>
          </label>

          {error && <div className="login-error">{error}</div>}

          <button className="btn primary block" disabled={loading}>
            {loading ? <span className="spinner" /> : <LogIn size={18} />} Se connecter
          </button>

          <div className="demo">
            <span>Comptes de démonstration</span>
            <div>
              <button type="button" onClick={() => demo('admin@rentcar.tn', 'admin123')}>Admin</button>
              <button type="button" onClick={() => demo('agent@rentcar.tn', 'agent123')}>Agent</button>
            </div>
          </div>
        </form>
      </section>
    </div>
  )
}
