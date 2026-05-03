import { useEffect, useMemo, useState } from 'react'
import { api } from '../api/client.js'

export default function Catalog({ onAdd }) {
  const [products, setProducts] = useState([])
  const [q, setQ] = useState('')
  const [category, setCategory] = useState('')
  const [loading, setLoading] = useState(true)
  const [err, setErr] = useState('')

  useEffect(() => {
    setLoading(true); setErr('')
    api.products({ q, category })
      .then(setProducts)
      .catch(e => setErr(e.message))
      .finally(() => setLoading(false))
  }, [q, category])

  const categories = useMemo(
    () => Array.from(new Set(products.map(p => p.category))),
    [products]
  )

  return (
    <section>
      <div className="filters">
        <input placeholder="Search products…" value={q} onChange={e => setQ(e.target.value)} />
        <select value={category} onChange={e => setCategory(e.target.value)}>
          <option value="">All categories</option>
          {categories.map(c => <option key={c} value={c}>{c}</option>)}
        </select>
      </div>
      {loading && <p className="muted">Loading…</p>}
      {err && <p className="err">Could not reach API: {err}</p>}
      <div className="grid">
        {products.map(p => (
          <article key={p.id} className="card">
            <img src={p.imageUrl} alt={p.name} />
            <h3>{p.name}</h3>
            <p className="muted">{p.description}</p>
            <div className="row">
              <strong>${Number(p.price).toFixed(2)}</strong>
              <span className={p.stock > 0 ? 'pill ok' : 'pill out'}>
                {p.stock > 0 ? `${p.stock} in stock` : 'Out of stock'}
              </span>
            </div>
            <button className="btn primary" disabled={p.stock === 0} onClick={() => onAdd(p)}>
              Add to cart
            </button>
          </article>
        ))}
      </div>
    </section>
  )
}
