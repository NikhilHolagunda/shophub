import { useEffect, useState } from 'react'
import Catalog from './components/Catalog.jsx'
import Cart from './components/Cart.jsx'
import Checkout from './components/Checkout.jsx'

const STORAGE_KEY = 'shophub.cart'

export default function App() {
  const [view, setView] = useState('shop')   // shop | checkout | done
  const [confirmed, setConfirmed] = useState(null)
  const [cart, setCart] = useState(() => {
    try { return JSON.parse(localStorage.getItem(STORAGE_KEY) || '[]') } catch { return [] }
  })

  useEffect(() => { localStorage.setItem(STORAGE_KEY, JSON.stringify(cart)) }, [cart])

  function addToCart(p) {
    setCart(prev => {
      const ex = prev.find(i => i.id === p.id)
      if (ex) return prev.map(i => i.id === p.id ? { ...i, quantity: Math.min(i.quantity + 1, p.stock) } : i)
      return [...prev, { id: p.id, name: p.name, price: Number(p.price), imageUrl: p.imageUrl, quantity: 1, stock: p.stock }]
    })
  }
  function setQty(id, q) {
    setCart(prev => prev
      .map(i => i.id === id ? { ...i, quantity: Math.max(1, Math.min(q, i.stock)) } : i)
      .filter(i => i.quantity > 0))
  }
  function remove(id) { setCart(prev => prev.filter(i => i.id !== id)) }
  const itemCount = cart.reduce((s, i) => s + i.quantity, 0)

  return (
    <>
      <header className="topbar">
        <h1 onClick={() => setView('shop')} style={{ cursor: 'pointer' }}>Shop<span>Hub</span></h1>
        <button className="btn" onClick={() => setView('cart')}>
          🛒 Cart {itemCount > 0 && <span className="badge">{itemCount}</span>}
        </button>
      </header>

      <main>
        {view === 'shop' && <Catalog onAdd={addToCart} />}
        {view === 'cart' && (
          <section>
            <h2>Your cart</h2>
            <Cart items={cart} onQty={setQty} onRemove={remove} onCheckout={() => setView('checkout')} />
            <button className="btn ghost" onClick={() => setView('shop')}>← Continue shopping</button>
          </section>
        )}
        {view === 'checkout' && (
          <Checkout
            items={cart}
            onCancel={() => setView('cart')}
            onPlaced={(resp) => { setCart([]); setConfirmed(resp); setView('done') }}
          />
        )}
        {view === 'done' && confirmed && (
          <section className="done">
            <h2>Thanks for your order, {confirmed.customerName}!</h2>
            <p className="muted">Order #{confirmed.id} · Total ${Number(confirmed.total).toFixed(2)}</p>
            <button className="btn primary" onClick={() => setView('shop')}>Back to store</button>
          </section>
        )}
      </main>
    </>
  )
}
