# ShopHub — E-Commerce Mini-Store

A small but production-shaped e-commerce app: catalog, cart, and checkout, built on Spring Boot REST + JPA + PostgreSQL with a React frontend.

> **Stack:** React 18 + Vite · Spring Boot 3.3 (Java 17) · Spring Data JPA · PostgreSQL 15 · Maven

## Live demo
- Frontend: `https://shophub-nikhil.vercel.app`
- API: `https://shophub-api.onrender.com`
- Health: `https://shophub-api.onrender.com/actuator/health`

## Start here (Windows, one click)

1. Install and open [Docker Desktop](https://www.docker.com/products/docker-desktop/).
2. Double-click **`Start ShopHub.bat`**. The first start takes a few minutes.
3. Your browser opens http://localhost:5173 with 6 sample products. Add some to the cart and check out.
4. When you are done, double-click **`Stop ShopHub.bat`**. Your orders are kept.

## Tests

Every push and pull request runs the backend tests and the frontend build on GitHub Actions. The
backend tests start the whole app on an empty, real PostgreSQL (Testcontainers) and check the catalog,
search, ordering, stock and validation. To run them yourself (Docker must be running):

```bash
cd backend && mvn verify
```

---

## 1. Requirements analysis

### Problem
Many "store" demos skip the realistic parts: persistence, order capture, and a clean separation between catalog and cart. ShopHub aims to be a small, faithful slice of a real store.

### Functional requirements
| ID | Requirement |
|----|-------------|
| FR-1 | Visitors can browse a product catalog with image, name, price, and stock |
| FR-2 | Visitors can search products by name and filter by category |
| FR-3 | Visitors can add products to a cart and adjust quantities |
| FR-4 | Cart is persisted in localStorage so a refresh doesn't lose it |
| FR-5 | Visitors can submit an order (name, email, address, items) |
| FR-6 | Submitting an order creates rows in `orders` and `order_items`, decrements `products.stock`, and returns an order id |
| FR-7 | Out-of-stock items can't be ordered |
| FR-8 | Admin (basic) endpoint to seed/reset products |

### Non-functional requirements
- Atomic order placement: stock decrement and order insert in one transaction.
- Layered architecture: Controller → Service → Repository.
- DTOs separate from JPA entities at the API boundary.
- API documented via Springdoc OpenAPI at `/swagger-ui.html`.

---

## 2. User stories

| ID | As a... | I want... | Acceptance criteria |
|----|---------|-----------|---------------------|
| US-1 | shopper | to see a grid of products with prices | GET /api/products returns ≥1 row; UI renders cards |
| US-2 | shopper | to search by keyword and filter by category | Query params `?q=`, `?category=` return narrowed list |
| US-3 | shopper | to add products to my cart | Click "Add" → cart count increments; localStorage updated |
| US-4 | shopper | to update quantities and remove items | +/- and × buttons work; total recomputes |
| US-5 | shopper | to check out by giving name, email, address | POST /api/orders returns 201 + orderId |
| US-6 | shopper | to be told if an item just went out of stock | API returns 409; UI shows error |
| US-7 | merchant | to see orders in a simple admin view | GET /api/admin/orders returns recent orders, only with the admin key |

---

## 3. Architecture

```
┌─────────────┐   JSON/REST   ┌────────────────────┐   JPA   ┌──────────────┐
│ React + Vite│──────────────►│  Spring Boot API   │────────►│ PostgreSQL   │
│ (Vercel)    │◄──────────────│  layered (C/S/R)   │◄────────│ (Render)     │
└─────────────┘               └────────────────────┘         └──────────────┘
```

**Layered packages:** `controller` → `service` → `repo` (Spring Data JPA) → `model` (entities). DTOs live in `dto/`.

### REST contract (excerpt)

| Method | Path | Body | Returns |
|--------|------|------|---------|
| GET | /api/products?q=&category= | — | 200 [ProductDto] |
| GET | /api/products/{id} | — | 200 ProductDto / 404 |
| POST | /api/orders | OrderRequest | 201 OrderResponse / 409 if stock |
| GET | /api/admin/orders | header `X-Admin-Key` | 200 [OrderResponse] / 401 without the right key |

---

## 4. Project layout

```
shophub/
├── backend/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/main/
│       ├── java/com/nikhil/shophub/
│       │   ├── ShopHubApplication.java
│       │   ├── config/CorsConfig.java
│       │   ├── controller/{ProductController,OrderController,AdminController}.java
│       │   ├── dto/{ProductDto,OrderRequest,OrderItemRequest,OrderResponse}.java
│       │   ├── model/{Product,Order,OrderItem}.java
│       │   ├── repo/{ProductRepository,OrderRepository}.java
│       │   └── service/{ProductService,OrderService}.java
│       └── resources/{application.yml,data.sql}
├── frontend/
│   ├── package.json
│   └── src/{App.jsx, api/client.js, components/{Catalog,Cart,Checkout}.jsx}
├── database/schema.sql
└── README.md
```

---

## 5. Local development

### Prerequisites
Java 17+, Maven 3.9+, Node 18+, PostgreSQL 15+.

```bash
# 1. Database
createdb shophub
psql shophub -f database/schema.sql

# 2. Backend
cd backend
export DATABASE_URL=jdbc:postgresql://localhost:5432/shophub
export DB_USER=postgres DB_PASS=postgres
mvn spring-boot:run                   # http://localhost:8080  /swagger-ui.html

# 3. Frontend
cd ../frontend
npm install
echo "VITE_API_URL=http://localhost:8080" > .env.local
npm run dev                            # http://localhost:5173
```

---

## 6. Environment

| Var | Where | Example |
|-----|-------|---------|
| `DATABASE_URL` | backend | `jdbc:postgresql://localhost:5432/shophub` (must start with `jdbc:`) |
| `DB_HOST`, `DB_PORT`, `DB_NAME` | backend | used instead of `DATABASE_URL` when it is not set (Render) |
| `ADMIN_API_KEY` | backend | any long random string; needed in the `X-Admin-Key` header for `/api/admin/**`. Empty = locked |
| `DB_USER`, `DB_PASS` | backend | `postgres` / `postgres` |
| `CORS_ORIGINS` | backend | `https://shophub-nikhil.vercel.app` |
| `VITE_API_URL` | frontend | `https://shophub-api.onrender.com` |

---

## 7. Deployment

### Backend → Render (Docker)
1. Push to GitHub.
2. Render → New → Web Service → Docker → root dir `backend`.
3. Or use the Blueprint (`render.yaml`): it creates the database, wires `DB_HOST`/`DB_PORT`/`DB_NAME`/`DB_USER`/`DB_PASS`, and generates `ADMIN_API_KEY`. Don't paste Render's `postgres://` connection string into `DATABASE_URL`; Spring needs `jdbc:`.

### Frontend → Vercel
`cd frontend && vercel`. Set `VITE_API_URL` env var.
