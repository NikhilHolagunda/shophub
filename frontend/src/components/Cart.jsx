export default function Cart({ items, onQty, onRemove, onCheckout }) {
  const total = items.reduce((s, i) => s + i.price * i.quantity, 0)
  if (items.length === 0) return <p className="muted">Your cart is empty.</p>
  return (
    <div className="cart">
      {items.map(i => (
        <div key={i.id} className="cart-row">
          <img src={i.imageUrl} alt="" />
          <div style={{ flex: 1 }}>
            <strong>{i.name}</strong>
            <div className="muted">${i.price.toFixed(2)}</div>
          </div>
          <div className="qty">
            <button onClick={() => onQty(i.id, i.quantity - 1)}>−</button>
            <span>{i.quantity}</span>
            <button onClick={() => onQty(i.id, i.quantity + 1)}>+</button>
          </div>
          <button className="link danger" onClick={() => onRemove(i.id)}>×</button>
        </div>
      ))}
      <div className="total"><span>Total</span><strong>${total.toFixed(2)}</strong></div>
      <button className="btn primary" onClick={onCheckout}>Checkout</button>
    </div>
  )
}
