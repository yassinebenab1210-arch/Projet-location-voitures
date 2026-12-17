import { useEffect, useState } from 'react'
import { TrendingUp, CalendarCheck, Trophy, Percent } from 'lucide-react'
import { api } from '../api'
import { PageHeader, StatCard, Empty, useToast, money } from '../components/ui'

const MOIS = ['Jan', 'Fév', 'Mar', 'Avr', 'Mai', 'Juin', 'Juil', 'Août', 'Sep', 'Oct', 'Nov', 'Déc']
const iso = (d) => d.toISOString().slice(0, 10)

function BarChart({ data, format = (v) => v, color }) {
  if (!data.length) return <Empty text="Pas encore de données." />
  const max = Math.max(...data.map((d) => d.value), 1)
  return (
    <div className="chart">
      {data.map((d) => (
        <div key={d.label} className="bar-col">
          <span className="bar-value">{format(d.value)}</span>
          <div className="bar" style={{ height: `${(d.value / max) * 100}%`, background: color }} />
          <span className="bar-label">{d.label}</span>
        </div>
      ))}
    </div>
  )
}

export default function Statistiques() {
  const toast = useToast()
  const [revenus, setRevenus] = useState([])
  const [resas, setResas] = useState([])
  const [top, setTop] = useState([])
  const [taux, setTaux] = useState(null)
  const [periode, setPeriode] = useState(() => {
    const now = new Date()
    return { dateDebut: iso(new Date(now.getFullYear(), now.getMonth(), 1)), dateFin: iso(now) }
  })

  useEffect(() => {
    const err = (e) => toast(e.message, 'error')
    api.get('/statistiques/revenus-mensuels').then(setRevenus).catch(err)
    api.get('/statistiques/reservations-mensuelles').then(setResas).catch(err)
    api.get('/statistiques/vehicules-plus-loues').then(setTop).catch(err)
  }, [])

  useEffect(() => {
    api.get(`/statistiques/taux-occupation?dateDebut=${periode.dateDebut}&dateFin=${periode.dateFin}`)
      .then(setTaux).catch(() => setTaux(null))
  }, [periode])

  const lbl = (r) => `${MOIS[r.mois - 1]} ${String(r.annee).slice(2)}`
  const totalRevenu = revenus.reduce((s, r) => s + Number(r.revenu), 0)
  const totalResas = resas.reduce((s, r) => s + r.nombreReservations, 0)
  const maxTop = Math.max(...top.map((t) => t.nombreLocations), 1)
  const tauxVal = Number(taux?.tauxOccupation ?? 0)

  return (
    <>
      <PageHeader title="Statistiques" subtitle="Vue d'ensemble de l'activité" />

      <div className="stats">
        <StatCard icon={TrendingUp} label="Revenu total" value={money(totalRevenu)} color="green" />
        <StatCard icon={CalendarCheck} label="Réservations" value={totalResas} />
        <StatCard icon={Trophy} label="Le plus loué" value={top[0] ? `${top[0].marque} ${top[0].modele}` : '—'} color="amber" />
        <StatCard icon={Percent} label="Taux d'occupation" value={`${tauxVal.toFixed(1)} %`} color="purple" />
      </div>

      <div className="grid-2">
        <div className="card">
          <h3>Revenus mensuels</h3>
          <BarChart data={revenus.map((r) => ({ label: lbl(r), value: Number(r.revenu) }))} format={(v) => `${Math.round(v)}`} />
        </div>
        <div className="card">
          <h3>Réservations par mois</h3>
          <BarChart data={resas.map((r) => ({ label: lbl(r), value: r.nombreReservations }))} color="linear-gradient(180deg,#a78bfa,#7c3aed)" />
        </div>

        <div className="card">
          <h3>Véhicules les plus loués</h3>
          {top.length === 0 ? <Empty text="Pas encore de données." /> : (
            <ol className="ranking">
              {top.map((t, i) => (
                <li key={t.vehiculeId}>
                  <span className={`rank r${i}`}>{i + 1}</span>
                  <div className="rank-body">
                    <div><b>{t.marque} {t.modele}</b><span>{t.nombreLocations} locations</span></div>
                    <div className="progress"><div style={{ width: `${(t.nombreLocations / maxTop) * 100}%` }} /></div>
                  </div>
                </li>
              ))}
            </ol>
          )}
        </div>

        <div className="card">
          <h3>Taux d'occupation</h3>
          <div className="period-inputs">
            <input type="date" value={periode.dateDebut} onChange={(e) => setPeriode({ ...periode, dateDebut: e.target.value })} />
            <span>→</span>
            <input type="date" value={periode.dateFin} onChange={(e) => setPeriode({ ...periode, dateFin: e.target.value })} />
          </div>
          <div className="gauge" style={{ '--p': Math.min(100, tauxVal) }}>
            <div><strong>{tauxVal.toFixed(1)}%</strong><span>occupation</span></div>
          </div>
          {taux && (
            <p className="muted center">{taux.joursLoues} jours loués sur {taux.capaciteTotale} possibles · {taux.nombreVehicules} véhicules</p>
          )}
        </div>
      </div>
    </>
  )
}
