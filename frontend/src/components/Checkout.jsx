import { useState } from 'react'
import { api } from '../api/client.js'

export default function Checkout({ items, onPlaced, onCancel }) {
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [address, setAddress] = useState('')
  const [busy, setBusy] = useState(false)
  const [err, setErr] = useState('')

  async function submit(e) {
    e.preventDefault()
    setBusy(true); setErr('')
    try {
      const order = {
        customerName: name, customerEmail: email, address,
        items: items.map(i => ({ productId: i.id, quantity: i.quantity }))
      }
      const resp = await api.placeOrder(order)
      onPlaced(resp)
    } catch (ex) {
      setErr(ex.message)
    } finally { setBusy(false) }
  }

  return (
    <form className="checkout" onSubmit={submit}>
      <h2>Checkout</h2>
      <label>Full name <input required value={name} onChange={e => setName(e.target.value)} /></label>
      <label>Email <input required type="email" value={email} onChange={e => setEmail(e.target.value)} /></label>
      <label>Address <textarea required value={address} onChange={e => setAddress(e.target.value)} /></label>
      {err && <p className="err">{err}</p>}
      <div className="row">
        <button className="btn ghost" type="button" onClick={onCancel}>Back</button>
        <button className="btn primary" disabled={busy}>{busy ? 'Placing…' : 'Place order'}</button>
      </div>
    </form>
  )
}
