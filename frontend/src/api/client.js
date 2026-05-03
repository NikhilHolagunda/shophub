const API = import.meta.env.VITE_API_URL || 'http://localhost:8080'

async function request(path, opts = {}) {
  const res = await fetch(`${API}${path}`, {
    headers: { 'Content-Type': 'application/json', ...opts.headers },
    ...opts
  })
  const data = res.status === 204 ? null : await res.json().catch(() => ({}))
  if (!res.ok) throw new Error(data.message || data.error || res.statusText)
  return data
}

export const api = {
  products: ({ q = '', category = '' } = {}) => {
    const p = new URLSearchParams()
    if (q) p.set('q', q)
    if (category) p.set('category', category)
    const qs = p.toString()
    return request(`/api/products${qs ? '?' + qs : ''}`)
  },
  placeOrder: (order) => request('/api/orders', { method: 'POST', body: JSON.stringify(order) })
}
