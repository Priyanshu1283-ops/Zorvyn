# Finance Dashboard Backend

A Spring Boot REST API for managing financial records with role-based access control.

## Tech Stack

- Java 21, Spring Boot 3.5
- Spring Security (JWT / stateless)
- Spring Data JPA + PostgreSQL
- MapStruct, Lombok
- SpringDoc OpenAPI (Swagger UI)

## Setup

### Prerequisites
- Java 21
- PostgreSQL running locally

### 1. Create the database
```sql
CREATE DATABASE finance_db;
```

### 2. Configure environment variables (or use defaults for local dev)

| Variable         | Default     | Description                        |
|------------------|-------------|------------------------------------|
| `DB_USERNAME`    | `postgres`  | PostgreSQL username                |
| `DB_PASSWORD`    | `postgres`  | PostgreSQL password                |
| `JWT_SECRET`     | built-in    | Base64-encoded 256-bit secret for JWT signing |
| `JWT_EXPIRATION_MS` | `86400000` | Token TTL in ms (24h)           |
| `ADMIN_SECRET`   | _(empty)_   | Secret key for admin registration  |

### 3. Run
```bash
./mvnw spring-boot:run
```

### 4. Swagger UI
```
http://localhost:8080/swagger-ui.html
```

---

## First Admin Setup

> **Important:** On first run, the admin secret is printed to the console logs. You must copy it from there to register the first admin. Look for this block in the startup output:

```
==========================================================
  No ADMIN_SECRET configured. Auto-generated secret:
  ADMIN_SECRET: xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx
  Use this to call POST /api/auth/register-admin
==========================================================
```

### Option A — Local dev (zero config)
If `ADMIN_SECRET` is not set, a secret is **auto-generated on every startup**. Retrieve it by calling:

```
GET /api/auth/admin-secret
```

This endpoint is protected with **HTTP Basic Auth**:

| Field    | Value         |
|----------|---------------|
| Username | `ZORVYN`      |
| Password | `For the win` |

```json
{ "adminSecret": "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx" }
```

> This endpoint is only available when `ADMIN_SECRET` env variable is **not** set. In production it returns 404.

### Option B — Production
Set the `ADMIN_SECRET` environment variable before starting the app. The secret will be loaded silently.

### Register Admin Endpoint
```
POST /api/auth/register-admin
```
```json
{
  "username": "admin",
  "email": "admin@example.com",
  "password": "securepassword",
  "adminSecret": "<secret from logs or env>"
}
```

> The secret remains valid for the lifetime of the app process. Multiple admins can be registered using the same secret. To rotate the secret, restart the app with a new `ADMIN_SECRET` env variable (or without one to auto-generate a new one).

---

## API Overview

### Auth — public
| Method | Endpoint                    | Description              |
|--------|-----------------------------|--------------------------|
| POST   | `/api/auth/register`        | Register as VIEWER       |
| POST   | `/api/auth/register-admin`  | Register as ADMIN (requires secret) |
| POST   | `/api/auth/login`           | Login, returns JWT token |
| GET    | `/api/auth/admin-secret`    | Get admin secret (Basic Auth, dev only) |

### Users — ADMIN only
| Method | Endpoint          | Description              |
|--------|-------------------|--------------------------|
| GET    | `/api/users`      | List all users (paged)   |
| GET    | `/api/users/{id}` | Get user by ID           |
| PATCH  | `/api/users/{id}` | Update role/status       |
| DELETE | `/api/users/{id}` | Delete user              |

### Transactions
| Method | Endpoint                   | Roles         | Description                    |
|--------|----------------------------|---------------|--------------------------------|
| GET    | `/api/transactions`        | ALL           | List with filters + pagination |
| GET    | `/api/transactions/{id}`   | ALL           | Get by ID                      |
| POST   | `/api/transactions`        | ADMIN         | Create transaction             |
| PUT    | `/api/transactions/{id}`   | ADMIN         | Update transaction             |
| DELETE | `/api/transactions/{id}`   | ADMIN         | Soft delete transaction        |

**Filter params for GET /api/transactions:**
- `type` — `INCOME` or `EXPENSE`
- `category` — string (case-insensitive)
- `dateFrom` — ISO date e.g. `2024-01-01`
- `dateTo` — ISO date e.g. `2024-12-31`
- `page`, `size`, `sort` — standard Spring pagination

### Dashboard
| Method | Endpoint                | Roles | Description                          |
|--------|-------------------------|-------|--------------------------------------|
| GET    | `/api/dashboard/summary`| ALL   | Summary: totals, trends, recent txns |

**Optional params:**
- `dateFrom`, `dateTo` — defaults to last 12 months if not provided

**Response includes:**
- `totalIncome`, `totalExpenses`, `netBalance`
- `categoryTotals` — map of category → total amount
- `recentTransactions` — last 5 transactions
- `monthlyTrends` — income + expenses per month in range

---

## Roles & Access

| Action                        | VIEWER | ADMIN |
|-------------------------------|--------|-------|
| Register (self)               | ✅     | ✅    |
| Login                         | ✅     | ✅    |
| View transactions             | ✅     | ✅    |
| View dashboard                | ✅     | ✅    |
| Create/Update/Delete txns     | ❌     | ✅    |
| Manage users                  | ❌     | ✅    |

---

## Assumptions & Design Decisions

1. **Two roles only** — VIEWER and ADMIN. The spec listed Analyst as an example, not a requirement. A clean two-role model is simpler and easier to reason about.
2. **Soft delete on transactions** — `deleted_at` column, filtered out via `@SQLRestriction`. Preserves audit history.
3. **Stateless JWT auth** — no sessions, token carries username and role.
4. **Multiple admins supported** — any number of admins can be registered using the admin secret. To promote an existing VIEWER, use `PATCH /api/users/{id}`.
5. **Dashboard date range** — defaults to last 12 months. Pass `dateFrom`/`dateTo` for custom range.
6. **Open self-registration** — defaults to VIEWER role. Admin can change roles via user management.
7. **MapStruct** for all entity↔DTO mapping — no manual field copying.
