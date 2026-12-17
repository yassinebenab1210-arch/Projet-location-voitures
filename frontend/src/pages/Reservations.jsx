import { useEffect, useState } from 'react'
import { CalendarCheck, Clock, CheckCircle2, XCircle, Plus, Check, X, ArrowRight } from 'lucide-react'
import { api } from '../api'
import { PageHeader, StatCard, Modal, Field, SearchBar, Table, Badge, Avatar, useToast, date, days, money } from '../components/ui'

const empty = { clientId: '', vehiculeId: '', dateDebut: '', dateFin: '' }
const FILTERS = { TOUS: 'Toutes', EN_ATTENTE: 'En attente', CONFIRMEE: 'Confirmées', ANNULEE: 'Annulées', TERMINEE: 'Terminées' }

export default function Reservations() {
  const toast = useToast()
  const [rows, setRows] = useState([])
  const [clients, setClients] = useState([])
  const [vehicules, setVehicules] = useState([])
  const [form, setForm] = useState(empty)
  const [open, setOpen] = useState(false)
  const [q, setQ] = useState('')
  const [filter, setFilter] = useState('TOUS')
  const [disponibles, setDisponibles] = useState(null)   // véhicules libres sur la période choisie

  const load = () => api.get('/reservations').then(setRows).catch((e) => toast(e.message, 'error'))
  useEffect(() => {
    load()
    api.get('/clients').then(setClients).catch(() => {})
    api.get('/vehicules').then(setVehicules).catch(() => {})
  }, [])

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })

  // dès que les deux dates sont choisies, on demande au backend les véhicules libres
  useEffect(() => {
    if (!form.dateDebut || !form.dateFin || form.dateFin <= form.dateDebut) { setDisponibles(null); return }
    api.get(`/reservations/disponibilites?debut=${form.dateDebut}&fin=${form.dateFin}`)
      .then((l) => {
        setDisponibles(l)
        if (form.vehiculeId && !l.some((v) => v.id === +form.vehiculeId)) setForm((f) => ({ ...f, vehiculeId: '' }))
      })
      .catch(() => setDisponibles(null))
  }, [form.dateDebut, form.dateFin])

  const today = new Date().toLocaleDateString('en-CA')   // AAAA-MM-JJ en heure locale
  const lendemain = (d) => { const x = new Date(d); x.setDate(x.getDate() + 1); return x.toISOString().slice(0, 10) }
  const choixVehicules = disponibles ?? vehicules.filter((v) => v.statut !== 'EN_MAINTENANCE')

  const count = (s) => rows.filter((r) => r.statut === s).length

  const action = async (r, verb, msg) => {
    try { await api.put(`/reservations/${r.id}/${verb}`); toast(msg); load() } catch (e) { toast(e.message, 'error') }
  }

  const submit = async (e) => {
    e.preventDefault()
    try {
      await api.post('/reservations', { ...form, clientId: +form.clientId, vehiculeId: +form.vehiculeId })
      toast('Réservation créée'); setForm(empty); setOpen(false); load()
    } catch (e) { toast(e.message, 'error') }
  }

  // Estimation du prix dans le formulaire
  const vehicule = vehicules.find((v) => v.id === +form.vehiculeId)
  const nbJours = form.dateDebut && form.dateFin ? days(form.dateDebut, form.dateFin) : 0
  const estimation = vehicule?.categorie ? nbJours * vehicule.categorie.prixParJour : 0

  const shown = rows
    .filter((r) => filter === 'TOUS' || r.statut === filter)
    .filter((r) => `${r.client?.nom} ${r.client?.prenom} ${r.vehicule?.marque} ${r.vehicule?.modele}`.toLowerCase().includes(q.toLowerCase()))

  return (
    <>
      <PageHeader title="Réservations" subtitle="Suivez et validez les demandes de location">
        <SearchBar value={q} onChange={setQ} placeholder="Client, véhicule…" />
        <button className="btn primary" onClick={() => setOpen(true)}><Plus size={18} /> Nouvelle réservation</button>
      </PageHeader>

      <div className="stats">
        <StatCard icon={CalendarCheck} label="Total" value={rows.length} />
        <StatCard icon={Clock} label="En attente" value={count('EN_ATTENTE')} color="amber" />
        <StatCard icon={CheckCircle2} label="Confirmées" value={count('CONFIRMEE')} color="green" />
        <StatCard icon={XCircle} label="Annulées" value={count('ANNULEE')} color="red" />
      </div>

      <div className="tabs">
        {Object.entries(FILTERS).map(([k, v]) => (
          <button key={k} className={filter === k ? 'active' : ''} onClick={() => setFilter(k)}>{v}</button>
        ))}
      </div>

      <div className="card">
        <Table rows={shown} empty="Aucune réservation." columns={[
          { label: 'Réf.', render: (r) => <span className="ref">#{r.id}</span> },
          { label: 'Client', render: (r) => (
            <div className="person"><Avatar name={`${r.client?.prenom} ${r.client?.nom}`} /><b>{r.client?.prenom} {r.client?.nom}</b></div>
          ) },
          { label: 'Véhicule', render: (r) => (
            <div className="stack"><b>{r.vehicule?.marque} {r.vehicule?.modele}</b><span>{r.vehicule?.immatriculation}</span></div>
          ) },
          { label: 'Période', render: (r) => (
            <div className="stack"><span className="period">{date(r.dateDebut)} <ArrowRight size={12} /> {date(r.dateFin)}</span><span>{days(r.dateDebut, r.dateFin)} jours</span></div>
          ) },
          { label: 'Statut', render: (r) => <Badge value={r.statut} /> },
          { label: '', render: (r) => r.statut === 'EN_ATTENTE' && (
            <div className="row-actions">
              <button className="icon-btn success" title="Confirmer" onClick={() => action(r, 'confirmer', 'Réservation confirmée')}><Check size={16} /></button>
              <button className="icon-btn danger" title="Annuler" onClick={() => action(r, 'annuler', 'Réservation annulée')}><X size={16} /></button>
            </div>
          ) },
        ]} />
      </div>

      <Modal open={open} title="Nouvelle réservation" onClose={() => setOpen(false)}>
        <form onSubmit={submit} className="form-grid">
          <Field label="Client">
            <select value={form.clientId} onChange={set('clientId')} required>
              <option value="">Choisir un client…</option>
              {clients.map((c) => <option key={c.id} value={c.id}>{c.prenom} {c.nom} — {c.cin}</option>)}
            </select>
          </Field>
          <Field label="Date de début"><input type="date" min={today} value={form.dateDebut} onChange={set('dateDebut')} required /></Field>
          <Field label="Date de fin"><input type="date" value={form.dateFin} min={form.dateDebut ? lendemain(form.dateDebut) : today} onChange={set('dateFin')} required /></Field>
          <Field label="Véhicule">
            <select value={form.vehiculeId} onChange={set('vehiculeId')} required>
              <option value="">{disponibles ? `${disponibles.length} véhicule(s) libre(s) sur la période…` : 'Choisir un véhicule…'}</option>
              {choixVehicules.map((v) => (
                <option key={v.id} value={v.id}>{v.marque} {v.modele} — {v.immatriculation}</option>
              ))}
            </select>
          </Field>
          {estimation > 0 && (
            <div className="estimate">
              <span>{nbJours} jours × {money(vehicule.categorie.prixParJour)}</span>
              <strong>{money(estimation)}</strong>
            </div>
          )}
          <div className="form-actions">
            <button type="button" className="btn" onClick={() => setOpen(false)}>Annuler</button>
            <button className="btn primary">Réserver</button>
          </div>
        </form>
      </Modal>
    </>
  )
}
