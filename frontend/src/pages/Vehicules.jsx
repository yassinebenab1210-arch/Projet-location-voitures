import { useEffect, useState } from 'react'
import { Car, CheckCircle2, KeyRound, Wrench, Plus, Trash2, Pencil, Gauge, Calendar, ArrowUpNarrowWide, ArrowDownWideNarrow, RotateCcw } from 'lucide-react'
import { api } from '../api'
import { useAuth } from '../auth'
import { PageHeader, StatCard, Modal, Field, SearchBar, Badge, Empty, useToast, money } from '../components/ui'

const empty = { immatriculation: '', marque: '', modele: '', annee: '', kilometrage: '', categorieId: '', statut: 'DISPONIBLE' }

export default function Vehicules() {
  const toast = useToast()
  const { isAdmin } = useAuth()
  const [rows, setRows] = useState([])
  const [categories, setCategories] = useState([])
  const [form, setForm] = useState(empty)
  const [open, setOpen] = useState(false)
  const [editing, setEditing] = useState(null)   // véhicule en cours de modification
  const [q, setQ] = useState('')
  const [filter, setFilter] = useState('TOUS')
  const [marque, setMarque] = useState('')
  const [categorieId, setCategorieId] = useState('')
  const [prixMax, setPrixMax] = useState(null)   // null = pas de limite
  const [ordre, setOrdre] = useState('asc')      // tri par prix

  const load = () => api.get('/vehicules').then(setRows).catch((e) => toast(e.message, 'error'))
  useEffect(() => { load(); api.get('/categories').then(setCategories).catch(() => {}) }, [])

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value })
  const count = (s) => rows.filter((v) => v.statut === s).length

  const openNew = () => { setEditing(null); setForm(empty); setOpen(true) }

  const openEdit = (v) => {
    setEditing(v)
    setForm({
      immatriculation: v.immatriculation, marque: v.marque, modele: v.modele,
      annee: v.annee, kilometrage: v.kilometrage, categorieId: v.categorie?.id ?? '', statut: v.statut,
    })
    setOpen(true)
  }

  const close = () => { setOpen(false); setEditing(null) }

  const submit = async (e) => {
    e.preventDefault()
    const body = { ...form, annee: +form.annee, kilometrage: +form.kilometrage, categorieId: +form.categorieId }
    try {
      if (editing) {
        // le statut LOUE est géré par les contrats : on ne l'envoie pas
        if (editing.statut === 'LOUE') delete body.statut
        await api.put(`/vehicules/${editing.id}`, body)
        toast('Véhicule modifié')
      } else {
        await api.post('/vehicules', body)
        toast('Véhicule ajouté')
      }
      setForm(empty); close(); load()
    } catch (e) { toast(e.message, 'error') }
  }

  const remove = async (v) => {
    if (!confirm(`Supprimer ${v.marque} ${v.modele} ?`)) return
    try { await api.del(`/vehicules/${v.id}`); toast('Véhicule supprimé'); load() } catch (e) { toast(e.message, 'error') }
  }

  const prix = (v) => Number(v.categorie?.prixParJour ?? 0)
  const marques = [...new Set(rows.map((v) => v.marque))].sort()
  const prixListe = rows.map(prix)
  const prixMin = prixListe.length ? Math.min(...prixListe) : 0
  const prixPlafond = prixListe.length ? Math.max(...prixListe) : 0
  const limite = prixMax ?? prixPlafond
  const filtresActifs = marque || categorieId || prixMax !== null

  const reset = () => { setMarque(''); setCategorieId(''); setPrixMax(null) }

  const shown = rows
    .filter((v) => filter === 'TOUS' || v.statut === filter)
    .filter((v) => `${v.marque} ${v.modele} ${v.immatriculation}`.toLowerCase().includes(q.toLowerCase()))
    .filter((v) => !marque || v.marque === marque)
    .filter((v) => !categorieId || v.categorie?.id === +categorieId)
    .filter((v) => prix(v) <= limite)
    .sort((a, b) => (ordre === 'asc' ? prix(a) - prix(b) : prix(b) - prix(a)))

  return (
    <>
      <PageHeader title="Véhicules" subtitle="Gérez votre flotte de voitures">
        <SearchBar value={q} onChange={setQ} />
        {isAdmin && <button className="btn primary" onClick={openNew}><Plus size={18} /> Nouveau véhicule</button>}
      </PageHeader>

      <div className="stats">
        <StatCard icon={Car} label="Total flotte" value={rows.length} />
        <StatCard icon={CheckCircle2} label="Disponibles" value={count('DISPONIBLE')} color="green" />
        <StatCard icon={KeyRound} label="Loués" value={count('LOUE')} color="amber" />
        <StatCard icon={Wrench} label="En maintenance" value={count('EN_MAINTENANCE')} color="red" />
      </div>

      <div className="tabs">
        {['TOUS', 'DISPONIBLE', 'LOUE', 'EN_MAINTENANCE'].map((s) => (
          <button key={s} className={filter === s ? 'active' : ''} onClick={() => setFilter(s)}>
            {{ TOUS: 'Tous', DISPONIBLE: 'Disponibles', LOUE: 'Loués', EN_MAINTENANCE: 'Maintenance' }[s]}
          </button>
        ))}
      </div>

      <div className="filters">
        <label className="filter">
          <span>Marque</span>
          <select value={marque} onChange={(e) => setMarque(e.target.value)}>
            <option value="">Toutes les marques</option>
            {marques.map((m) => <option key={m} value={m}>{m}</option>)}
          </select>
        </label>
        <label className="filter">
          <span>Catégorie</span>
          <select value={categorieId} onChange={(e) => setCategorieId(e.target.value)}>
            <option value="">Toutes les catégories</option>
            {categories.map((c) => <option key={c.id} value={c.id}>{c.libelle}</option>)}
          </select>
        </label>
        <label className="filter price-filter">
          <span>Prix max : <b>{money(limite)}</b> / jour</span>
          <input type="range" min={prixMin} max={prixPlafond} step="5" value={limite}
            disabled={prixMin === prixPlafond}
            onChange={(e) => setPrixMax(+e.target.value >= prixPlafond ? null : +e.target.value)} />
          <div className="range-labels"><small>{money(prixMin)}</small><small>{money(prixPlafond)}</small></div>
        </label>
        <div className="filter-actions">
          <button className="btn small" onClick={() => setOrdre(ordre === 'asc' ? 'desc' : 'asc')}
            title="Changer l'ordre de tri">
            {ordre === 'asc' ? <ArrowUpNarrowWide size={15} /> : <ArrowDownWideNarrow size={15} />}
            Prix {ordre === 'asc' ? 'croissant' : 'décroissant'}
          </button>
          {filtresActifs && (
            <button className="btn small ghost" onClick={reset}><RotateCcw size={14} /> Réinitialiser</button>
          )}
        </div>
      </div>

      <p className="result-count">{shown.length} véhicule{shown.length > 1 ? 's' : ''} trouvé{shown.length > 1 ? 's' : ''}</p>

      {shown.length === 0 ? <Empty text="Aucun véhicule ne correspond à ces filtres." /> : (
        <div className="car-grid">
          {shown.map((v) => (
            <div key={v.id} className="car-card">
              <div className={`car-visual c${v.id % 5}`}>
                <Car size={56} strokeWidth={1.3} />
                <Badge value={v.statut} />
              </div>
              <div className="car-body">
                <div className="car-title">
                  <div>
                    <h3>{v.marque} {v.modele}</h3>
                    <span className="muted">{v.categorie?.libelle ?? 'Sans catégorie'}</span>
                  </div>
                  <div className="plate">{v.immatriculation}</div>
                </div>
                <div className="car-meta">
                  <span><Calendar size={14} /> {v.annee}</span>
                  <span><Gauge size={14} /> {v.kilometrage?.toLocaleString('fr-FR')} km</span>
                </div>
                <div className="car-footer">
                  <div className="price">{v.categorie ? money(v.categorie.prixParJour) : '—'}<small> / jour</small></div>
                  {isAdmin && (
                    <div className="row-actions">
                      <button className="icon-btn" title="Modifier" onClick={() => openEdit(v)}><Pencil size={16} /></button>
                      <button className="icon-btn danger" title="Supprimer" onClick={() => remove(v)}><Trash2 size={16} /></button>
                    </div>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      <Modal open={open} title={editing ? `Modifier ${editing.marque} ${editing.modele}` : 'Nouveau véhicule'} onClose={close}>
        <form onSubmit={submit} className="form-grid">
          <Field label="Marque"><input value={form.marque} onChange={set('marque')} placeholder="Peugeot" required /></Field>
          <Field label="Modèle"><input value={form.modele} onChange={set('modele')} placeholder="208" required /></Field>
          <Field label="Immatriculation"><input value={form.immatriculation} onChange={set('immatriculation')} placeholder="123 TUN 4567" required /></Field>
          <Field label="Catégorie">
            <select value={form.categorieId} onChange={set('categorieId')} required>
              <option value="">Choisir…</option>
              {categories.map((c) => <option key={c.id} value={c.id}>{c.libelle} — {money(c.prixParJour)}/j</option>)}
            </select>
          </Field>
          <Field label="Année"><input type="number" value={form.annee} onChange={set('annee')} placeholder="2023" required /></Field>
          <Field label="Kilométrage">
            <input type="number" min={editing ? editing.kilometrage : 0} value={form.kilometrage} onChange={set('kilometrage')} placeholder="15000" required />
          </Field>
          {editing && (
            <Field label="Statut">
              {editing.statut === 'LOUE' ? (
                <select disabled><option>Loué (géré par les contrats)</option></select>
              ) : (
                <select value={form.statut} onChange={set('statut')}>
                  <option value="DISPONIBLE">Disponible</option>
                  <option value="EN_MAINTENANCE">En maintenance</option>
                </select>
              )}
            </Field>
          )}
          <div className="form-actions">
            <button type="button" className="btn" onClick={close}>Annuler</button>
            <button className="btn primary">{editing ? 'Enregistrer les modifications' : 'Enregistrer'}</button>
          </div>
        </form>
      </Modal>
    </>
  )
}
