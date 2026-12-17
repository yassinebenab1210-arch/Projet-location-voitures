import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { X, CheckCircle2, AlertCircle, Search, Inbox } from 'lucide-react'

/* ---------- Toasts ---------- */
const ToastCtx = createContext(() => {})
export const useToast = () => useContext(ToastCtx)

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([])
  const push = useCallback((message, type = 'success') => {
    const id = Date.now() + Math.random()
    setToasts((t) => [...t, { id, message, type }])
    setTimeout(() => setToasts((t) => t.filter((x) => x.id !== id)), 3500)
  }, [])
  return (
    <ToastCtx.Provider value={push}>
      {children}
      <div className="toasts">
        {toasts.map((t) => (
          <div key={t.id} className={`toast ${t.type}`}>
            {t.type === 'error' ? <AlertCircle size={18} /> : <CheckCircle2 size={18} />}
            {t.message}
          </div>
        ))}
      </div>
    </ToastCtx.Provider>
  )
}

/* ---------- Layout ---------- */
export function PageHeader({ title, subtitle, children }) {
  return (
    <div className="page-header">
      <div>
        <h1>{title}</h1>
        {subtitle && <p>{subtitle}</p>}
      </div>
      <div className="actions">{children}</div>
    </div>
  )
}

export function StatCard({ icon: Icon, label, value, color = 'blue' }) {
  return (
    <div className="stat-card">
      <div className={`stat-icon ${color}`}><Icon size={22} /></div>
      <div>
        <span>{label}</span>
        <strong>{value}</strong>
      </div>
    </div>
  )
}

export function Modal({ open, title, onClose, children }) {
  useEffect(() => {
    const esc = (e) => e.key === 'Escape' && onClose()
    window.addEventListener('keydown', esc)
    return () => window.removeEventListener('keydown', esc)
  }, [onClose])
  if (!open) return null
  return (
    <div className="overlay" onMouseDown={onClose}>
      <div className="modal" onMouseDown={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h3>{title}</h3>
          <button className="icon-btn" onClick={onClose}><X size={18} /></button>
        </div>
        {children}
      </div>
    </div>
  )
}

export function Field({ label, children }) {
  return <label className="field"><span>{label}</span>{children}</label>
}

export function SearchBar({ value, onChange, placeholder = 'Rechercher…' }) {
  return (
    <div className="search">
      <Search size={16} />
      <input value={value} onChange={(e) => onChange(e.target.value)} placeholder={placeholder} />
    </div>
  )
}

const LABELS = {
  DISPONIBLE: 'Disponible', LOUE: 'Loué', EN_MAINTENANCE: 'Maintenance',
  EN_ATTENTE: 'En attente', CONFIRMEE: 'Confirmée', ANNULEE: 'Annulée', TERMINEE: 'Terminée',
  EN_COURS: 'En cours', TERMINE: 'Terminé',
  ESPECES: 'Espèces', CARTE: 'Carte', VIREMENT: 'Virement',
}
export const label = (v) => LABELS[v] ?? v

export function Badge({ value }) {
  return <span className={`badge ${value}`}><i />{label(value)}</span>
}

export function Table({ columns, rows, empty = 'Aucune donnée pour le moment.' }) {
  if (!rows.length) return <Empty text={empty} />
  return (
    <div className="table-wrap">
      <table>
        <thead><tr>{columns.map((c) => <th key={c.label}>{c.label}</th>)}</tr></thead>
        <tbody>
          {rows.map((r, i) => (
            <tr key={r.id ?? i}>{columns.map((c) => <td key={c.label}>{c.render(r)}</td>)}</tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export function Empty({ text }) {
  return <div className="empty"><Inbox size={36} /><p>{text}</p></div>
}

export function Avatar({ name = '' }) {
  const initials = name.split(' ').map((n) => n[0]).join('').slice(0, 2).toUpperCase()
  const hue = [...name].reduce((a, c) => a + c.charCodeAt(0), 0) % 360
  return <div className="avatar" style={{ background: `hsl(${hue} 70% 92%)`, color: `hsl(${hue} 60% 35%)` }}>{initials}</div>
}

export const money = (n) => `${Number(n ?? 0).toLocaleString('fr-TN', { minimumFractionDigits: 0, maximumFractionDigits: 2 })} DT`
export const date = (d) => (d ? new Date(d).toLocaleDateString('fr-FR', { day: '2-digit', month: 'short', year: 'numeric' }) : '—')
export const days = (a, b) => Math.max(1, Math.round((new Date(b) - new Date(a)) / 86400000) + 1)
