import { useEffect, useState } from 'react'
import { FileText, PlayCircle, CheckCircle2, Wallet, Plus, CreditCard, Undo2, Banknote, Landmark } from 'lucide-react'
import { api } from '../api'
import { PageHeader, StatCard, Modal, Field, SearchBar, Table, Badge, Avatar, Empty, useToast, date, money, label } from '../components/ui'

const paye = (c) => (c.paiements ?? []).reduce((s, p) => s + Number(p.montant), 0)
const MODE_ICON = { ESPECES: Banknote, CARTE: CreditCard, VIREMENT: Landmark }

export default function Contrats() {
  const toast = useToast()
  const [rows, setRows] = useState([])
  const [reservations, setReservations] = useState([])
  const [q, setQ] = useState('')
  const [newOpen, setNewOpen] = useState(false)
  const [reservationId, setReservationId] = useState('')
  const [retour, setRetour] = useState(null)     // contrat à clôturer
  const [km, setKm] = useState('')
  const [selected, setSelected] = useState(null) // contrat ouvert (paiements)
  const [situation, setSituation] = useState(null)
  const [paiement, setPaiement] = useState({ montant: '', mode: 'ESPECES' })

  const load = () => api.get('/contrats').then(setRows).catch((e) => toast(e.message, 'error'))
  const loadReservations = () =>
    api.get('/reservations').then((l) => setReservations(l.filter((r) => r.statut === 'CONFIRMEE'))).catch(() => {})
  useEffect(() => { load(); loadReservations() }, [])

  const openPaiements = async (c) => {
    try {
      const [contrat, sit] = await Promise.all([api.get(`/contrats/${c.id}`), api.get(`/contrats/${c.id}/situation`)])
      setSelected(contrat); setSituation(sit)
    } catch (e) { toast(e.message, 'error') }
  }

  const closePaiements = () => { setSelected(null); setSituation(null) }

  const creer = async (e) => {
    e.preventDefault()
    try {
      await api.post('/contrats', { reservationId: +reservationId })
      toast('Contrat créé'); setReservationId(''); setNewOpen(false); load(); loadReservations()
    } catch (e) { toast(e.message, 'error') }
  }

  const cloturer = async (e) => {
    e.preventDefault()
    try {
      await api.put(`/contrats/${retour.id}/retour`, { kilometrageRetour: +km })
      toast('Véhicule retourné, contrat terminé'); setRetour(null); setKm(''); load()
    } catch (e) { toast(e.message, 'error') }
  }

  const payer = async (e) => {
    e.preventDefault()
    try {
      await api.post('/paiements', { contratId: selected.id, montant: +paiement.montant, mode: paiement.mode })
      toast('Paiement enregistré'); setPaiement({ montant: '', mode: 'ESPECES' }); openPaiements(selected); load()
    } catch (e) { toast(e.message, 'error') }
  }

  // réservations confirmées qui n'ont pas encore de contrat
  const sansContrat = reservations.filter((r) => !rows.some((c) => c.reservation?.id === r.id))

  const totalCA = rows.reduce((s, c) => s + Number(c.montantTotal ?? 0), 0)
  const totalPaye = rows.reduce((s, c) => s + paye(c), 0)

  const shown = rows.filter((c) =>
    `${c.id} ${c.reservation?.client?.nom} ${c.reservation?.client?.prenom} ${c.reservation?.vehicule?.marque}`.toLowerCase().includes(q.toLowerCase()))

  return (
    <>
      <PageHeader title="Contrats & Paiements" subtitle="Contrats de location, retours et encaissements">
        <SearchBar value={q} onChange={setQ} placeholder="N°, client, véhicule…" />
        <button className="btn primary" onClick={() => setNewOpen(true)}><Plus size={18} /> Nouveau contrat</button>
      </PageHeader>

      <div className="stats">
        <StatCard icon={PlayCircle} label="En cours" value={rows.filter((c) => c.statut === 'EN_COURS').length} color="amber" />
        <StatCard icon={CheckCircle2} label="Terminés" value={rows.filter((c) => c.statut === 'TERMINE').length} color="green" />
        <StatCard icon={FileText} label="Montant total" value={money(totalCA)} />
        <StatCard icon={Wallet} label="Reste à encaisser" value={money(totalCA - totalPaye)} color="red" />
      </div>

      <div className="card">
        <Table rows={shown} empty="Aucun contrat." columns={[
          { label: 'Contrat', render: (c) => <span className="ref">#{c.id}</span> },
          { label: 'Client', render: (c) => {
            const n = `${c.reservation?.client?.prenom ?? ''} ${c.reservation?.client?.nom ?? ''}`
            return <div className="person"><Avatar name={n} /><b>{n}</b></div>
          } },
          { label: 'Véhicule', render: (c) => (
            <div className="stack"><b>{c.reservation?.vehicule?.marque} {c.reservation?.vehicule?.modele}</b><span>{c.kilometrageDepart} km au départ</span></div>
          ) },
          { label: 'Période', render: (c) => <div className="stack"><span>{date(c.dateDebut)}</span><span>→ {date(c.dateFin)}</span></div> },
          { label: 'Paiement', render: (c) => {
            const pct = c.montantTotal ? Math.min(100, (paye(c) / c.montantTotal) * 100) : 0
            return (
              <div className="pay">
                <div className="pay-line"><b>{money(paye(c))}</b><span>/ {money(c.montantTotal)}</span></div>
                <div className="progress"><div style={{ width: `${pct}%` }} className={pct >= 100 ? 'full' : ''} /></div>
              </div>
            )
          } },
          { label: 'Statut', render: (c) => <Badge value={c.statut} /> },
          { label: '', render: (c) => (
            <div className="row-actions">
              <button className="btn small" onClick={() => openPaiements(c)}><CreditCard size={14} /> Paiements</button>
              {c.statut === 'EN_COURS' && (
                <button className="btn small" onClick={() => setRetour(c)}><Undo2 size={14} /> Retour</button>
              )}
            </div>
          ) },
        ]} />
      </div>

      {/* Nouveau contrat */}
      <Modal open={newOpen} title="Nouveau contrat" onClose={() => setNewOpen(false)}>
        <form onSubmit={creer} className="form-grid">
          <Field label="Réservation confirmée">
            <select value={reservationId} onChange={(e) => setReservationId(e.target.value)} required>
              <option value="">Choisir…</option>
              {sansContrat.map((r) => (
                <option key={r.id} value={r.id}>#{r.id} · {r.client?.prenom} {r.client?.nom} · {r.vehicule?.marque} {r.vehicule?.modele} ({date(r.dateDebut)} → {date(r.dateFin)})</option>
              ))}
            </select>
          </Field>
          {sansContrat.length === 0 && <p className="muted full">Aucune réservation confirmée sans contrat.</p>}
          <div className="form-actions">
            <button type="button" className="btn" onClick={() => setNewOpen(false)}>Annuler</button>
            <button className="btn primary">Créer le contrat</button>
          </div>
        </form>
      </Modal>

      {/* Retour véhicule */}
      <Modal open={!!retour} title={`Retour du véhicule · contrat #${retour?.id}`} onClose={() => setRetour(null)}>
        <form onSubmit={cloturer} className="form-grid">
          <p className="muted full">Kilométrage au départ : <b>{retour?.kilometrageDepart} km</b></p>
          <Field label="Kilométrage au retour">
            <input type="number" min={retour?.kilometrageDepart} value={km} onChange={(e) => setKm(e.target.value)} required />
          </Field>
          {km && <p className="estimate"><span>Distance parcourue</span><strong>{(km - retour?.kilometrageDepart).toLocaleString('fr-FR')} km</strong></p>}
          <div className="form-actions">
            <button type="button" className="btn" onClick={() => setRetour(null)}>Annuler</button>
            <button className="btn primary">Clôturer le contrat</button>
          </div>
        </form>
      </Modal>

      {/* Paiements */}
      <Modal open={!!selected && !!situation} title={`Paiements · contrat #${selected?.id}`} onClose={closePaiements}>
        {selected && situation && (
          <>
            <div className="summary">
              <div><span>Total</span><b>{money(situation.montantTotal)}</b></div>
              <div><span>Payé</span><b className="green">{money(situation.montantPaye)}</b></div>
              <div><span>Reste</span><b className="red">{money(situation.resteAPayer)}</b></div>
            </div>
            <div className="progress big">
              <div className={situation.solde ? 'full' : ''}
                style={{ width: `${situation.montantTotal ? Math.min(100, (situation.montantPaye / situation.montantTotal) * 100) : 0}%` }} />
            </div>

            {situation.solde ? (
              <div className="solde"><CheckCircle2 size={18} /> Contrat entièrement soldé</div>
            ) : (
              <form onSubmit={payer} className="pay-form">
                <input type="number" step="0.01" max={situation.resteAPayer} placeholder="Montant (DT)" value={paiement.montant}
                  onChange={(e) => setPaiement({ ...paiement, montant: e.target.value })} required />
                <div className="modes">
                  {['ESPECES', 'CARTE', 'VIREMENT'].map((m) => {
                    const Icon = MODE_ICON[m]
                    return (
                      <button type="button" key={m} className={paiement.mode === m ? 'active' : ''} onClick={() => setPaiement({ ...paiement, mode: m })}>
                        <Icon size={16} /> {label(m)}
                      </button>
                    )
                  })}
                </div>
                <button className="btn primary">Encaisser</button>
              </form>
            )}

            <h4>Historique</h4>
            {(selected.paiements ?? []).length === 0 ? <Empty text="Aucun paiement." /> : (
              <ul className="history">
                {selected.paiements.map((p) => {
                  const Icon = MODE_ICON[p.mode] ?? Wallet
                  return (
                    <li key={p.id}>
                      <div className="stat-icon green small"><Icon size={16} /></div>
                      <div><b>{label(p.mode)}</b><span>{date(p.datePaiement)}</span></div>
                      <strong>+ {money(p.montant)}</strong>
                    </li>
                  )
                })}
              </ul>
            )}
          </>
        )}
      </Modal>
    </>
  )
}
