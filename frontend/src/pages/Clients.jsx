import { useEffect, useState } from 'react'
import { Users, IdCard, AlertTriangle, Plus, Trash2, Mail, Phone } from 'lucide-react'
import { api } from '../api'
import { useAuth } from '../auth'
import { PageHeader, StatCard, Modal, Field, SearchBar, Table, Avatar, useToast, date } from '../components/ui'

const empty = { nom: '', prenom: '', cin: '', email: '', telephone: '', numPermis: '', dateExpirationPermis: '' }

const permisExpire = (c) => c.dateExpirationPermis && new Date(c.dateExpirationPermis) < new Date()

export default function Clients() {
  const toast = useToast()
  const { isAdmin } = useAuth()
  const [rows, setRows] = useState([])
  const [form, setForm] = useState(empty)
  const [open, setOpen] = useState(false)
  const [q, setQ] = useState('')

  const load = () => api.get('/clients').then(setRows).catch((e) => toast(e.message, 'error'))
  useEffect(() => { load() }, [])

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })

  const submit = async (e) => {
    e.preventDefault()
    try { await api.post('/clients', form); toast('Client ajouté'); setForm(empty); setOpen(false); load() }
    catch (e) { toast(e.message, 'error') }
  }

  const remove = async (c) => {
    if (!confirm(`Supprimer ${c.prenom} ${c.nom} ?`)) return
    try { await api.del(`/clients/${c.id}`); toast('Client supprimé'); load() } catch (e) { toast(e.message, 'error') }
  }

  const shown = rows.filter((c) => `${c.nom} ${c.prenom} ${c.cin} ${c.email}`.toLowerCase().includes(q.toLowerCase()))

  return (
    <>
      <PageHeader title="Clients" subtitle="Votre base de clients">
        <SearchBar value={q} onChange={setQ} placeholder="Nom, CIN, email…" />
        <button className="btn primary" onClick={() => setOpen(true)}><Plus size={18} /> Nouveau client</button>
      </PageHeader>

      <div className="stats">
        <StatCard icon={Users} label="Clients" value={rows.length} />
        <StatCard icon={IdCard} label="Permis valides" value={rows.filter((c) => !permisExpire(c)).length} color="green" />
        <StatCard icon={AlertTriangle} label="Permis expirés" value={rows.filter(permisExpire).length} color="red" />
      </div>

      <div className="card">
        <Table rows={shown} empty="Aucun client trouvé." columns={[
          { label: 'Client', render: (c) => (
            <div className="person"><Avatar name={`${c.prenom} ${c.nom}`} /><div><b>{c.prenom} {c.nom}</b><span>CIN {c.cin}</span></div></div>
          ) },
          { label: 'Contact', render: (c) => (
            <div className="stack">
              {c.email && <span><Mail size={13} /> {c.email}</span>}
              {c.telephone && <span><Phone size={13} /> {c.telephone}</span>}
            </div>
          ) },
          { label: 'Permis', render: (c) => c.numPermis || '—' },
          { label: 'Expiration', render: (c) => (
            <span className={`badge ${permisExpire(c) ? 'ANNULEE' : 'DISPONIBLE'}`}><i />{date(c.dateExpirationPermis)}</span>
          ) },
          { label: '', render: (c) => isAdmin && <button className="icon-btn danger" onClick={() => remove(c)}><Trash2 size={16} /></button> },
        ]} />
      </div>

      <Modal open={open} title="Nouveau client" onClose={() => setOpen(false)}>
        <form onSubmit={submit} className="form-grid">
          <Field label="Prénom"><input value={form.prenom} onChange={set('prenom')} required /></Field>
          <Field label="Nom"><input value={form.nom} onChange={set('nom')} required /></Field>
          <Field label="CIN"><input value={form.cin} onChange={set('cin')} maxLength={8} required /></Field>
          <Field label="Téléphone"><input value={form.telephone} onChange={set('telephone')} /></Field>
          <Field label="Email"><input type="email" value={form.email} onChange={set('email')} /></Field>
          <Field label="N° permis"><input value={form.numPermis} onChange={set('numPermis')} required /></Field>
          <Field label="Expiration du permis"><input type="date" value={form.dateExpirationPermis} onChange={set('dateExpirationPermis')} required /></Field>
          <div className="form-actions">
            <button type="button" className="btn" onClick={() => setOpen(false)}>Annuler</button>
            <button className="btn primary">Enregistrer</button>
          </div>
        </form>
      </Modal>
    </>
  )
}
