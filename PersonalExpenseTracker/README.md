# FinTrack — Personal Expense Tracker

A production-ready full-stack **Personal Expense Tracker** built with **Java 21 (Spring Boot 3)**, **React + Vite + Tailwind CSS**, and **Supabase PostgreSQL** with Row Level Security (RLS), designed for **single-project deployment on Vercel** using Vercel Services and the Container Runtime.

---

## 1. Problem Statement & Objectives

Managing personal finances across multiple income streams, recurring expenses, and monthly category budgets requires real-time visibility, strict data integrity, and secure multi-user isolation.

**Objectives:**
- Record and manage income and expense transactions using Java OOP inheritance and polymorphism.
- Organize transactions into default and custom categories with color/icon metadata.
- Set monthly category budgets with real-time utilization tracking and warning/exceeded alerts (0–74% Normal, 75–99% Warning, 100%+ Exceeded).
- Visualize cashflow, spending trends, and category breakdowns with interactive charts.
- Enforce end-to-end authentication and row-level data isolation via Supabase JWTs and PostgreSQL RLS.

---

## 2. Four Core Academic Modules

1. **Module A — Transaction Hierarchy (OOP)**:
   - Abstract `Transaction` JPA entity (`SINGLE_TABLE` inheritance with `type` discriminator).
   - Concrete `Income` and `Expense` subclasses overriding `getTransactionType()`, `getSignedAmount()`, and `impactsBudget()`.
   - Full CRUD, search, filtering (type, category, date range), sorting (date, amount), and pagination.
2. **Module B — Category & Budget Management**:
   - 15 default categories (5 Income, 10 Expense) seeded automatically on signup.
   - Custom category creation/editing and deletion protection for categories in use.
   - Monthly category budgets with duplicate prevention (`UNIQUE (user_id, category_id, month, year)`), remaining budget calculation, and status alerts.
3. **Module C — Summaries & Analytics**:
   - Dashboard KPIs: Total Income, Total Expenses, Available Balance, Remaining Monthly Budget, Highest Spending Category, Monthly Savings.
   - Interactive Recharts visualizations: Income vs Expense bar chart, Monthly Spending & Savings area chart, Category Expense donut chart, Daily Cashflow line chart.
   - Date range presets (`CURRENT_MONTH`, `PREVIOUS_MONTH`, `LAST_3_MONTHS`, `LAST_6_MONTHS`, `CURRENT_YEAR`, `CUSTOM`).
4. **Module D — Persistence & Validation**:
   - Supabase PostgreSQL persistence with foreign keys, check constraints, and indexes.
   - `BigDecimal` arithmetic throughout Java services (no floating-point math for money).
   - Bean Validation (`@Valid`) and centralized `@RestControllerAdvice` error handling.

---

## 3. Technology Stack

| Layer | Technologies |
|-------|-------------|
| **Frontend** | React 18, Vite, Tailwind CSS, Recharts, Lucide React, React Router v6, Supabase JS |
| **Backend** | Java 21, Spring Boot 3.4, Spring Web, Spring Security (OAuth2 Resource Server JWT), Spring Data JPA, Spring AOP, Bean Validation, Maven |
| **Database & Auth** | Supabase PostgreSQL, Supabase Auth, Row Level Security (RLS) |
| **Deployment** | Vercel (Single Project), Vercel Services, Vercel Container Runtime (`Dockerfile`) |

---

## 4. Architecture Diagram

```
+-------------------------------------------------------------------+
|                     Vercel Single Domain                          |
|                                                                   |
|   /*  ──────────────────────────▶  Frontend Service (React/Vite)  |
|                                           │                       |
|                                           │ Supabase Auth (JWT)   |
|                                           ▼                       |
|   /api/*  ──────────────────────▶  Backend Service (Spring Boot)  |
|                                    Docker Container (Java 21)     |
|                                           │                       |
|                                           │ JDBC + Transaction    |
|                                           │ Scoped JWT Claims     |
|                                           ▼                       |
|                                    Supabase PostgreSQL + RLS      |
+-------------------------------------------------------------------+
```

---

## 5. Database Schema & RLS Security

The complete SQL schema is in [`supabase/schema.sql`](supabase/schema.sql).

- **`profiles`**: `id (PK, FK auth.users)`, `full_name`, `currency` (default `'INR'`), `created_at`
- **`categories`**: `id (PK)`, `user_id (FK)`, `name`, `type ('INCOME'|'EXPENSE')`, `color`, `icon`, `created_at`
- **`transactions`**: `id (PK)`, `user_id (FK)`, `category_id (FK RESTRICT)`, `title`, `amount NUMERIC(12,2) > 0`, `type ('INCOME'|'EXPENSE')`, `description`, `transaction_date`, `created_at`
- **`budgets`**: `id (PK)`, `user_id (FK)`, `category_id (FK RESTRICT)`, `amount NUMERIC(12,2) > 0`, `month (1-12)`, `year`, `created_at`, `UNIQUE(user_id, category_id, month, year)`

### RLS Enforcement with Spring Boot JDBC/JPA
1. Spring Security verifies the Supabase JWT signature against `SUPABASE_JWKS_URL` and extracts the `sub` UUID via `AuthenticatedUser`.
2. `RlsContextAspect` runs before every `@Transactional` service method and executes `set_config('request.jwt.claim.sub', <uuid>, true)` so PostgreSQL's `auth.uid()` evaluates to the authenticated user.
3. Connect Spring Boot using a restricted `NOBYPASSRLS` PostgreSQL role (`app_user`) so RLS policies are enforced at the database layer in addition to service-layer `userId` checks.

---

## 6. REST API Endpoints

All `/api/**` endpoints (except `/api/health`) require `Authorization: Bearer <supabase_access_token>`.

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/health` | Health check |
| `GET` | `/api/profile` | Get user profile & currency |
| `PUT` | `/api/profile` | Update full name & currency |
| `GET` | `/api/transactions` | Paginated, filtered, sorted transactions |
| `POST` | `/api/transactions` | Create Income or Expense |
| `PUT` | `/api/transactions/{id}` | Update transaction |
| `DELETE` | `/api/transactions/{id}` | Delete transaction |
| `GET` | `/api/categories` | List categories (optional `?type=`) |
| `POST` | `/api/categories` | Create custom category |
| `PUT` | `/api/categories/{id}` | Update category |
| `DELETE` | `/api/categories/{id}` | Delete unused category |
| `GET` | `/api/budgets` | List budgets with spent/remaining/status |
| `POST` | `/api/budgets` | Create monthly category budget |
| `PUT` | `/api/budgets/{id}` | Update budget |
| `DELETE` | `/api/budgets/{id}` | Delete budget |
| `GET` | `/api/dashboard/summary` | Monthly KPIs, budgets, charts |
| `GET` | `/api/dashboard/recent-transactions` | Latest 10 transactions |
| `GET` | `/api/analytics/monthly` | Monthly income vs expense & savings |
| `GET` | `/api/analytics/categories` | Category expense breakdown |
| `GET` | `/api/analytics/trends` | Daily income & expense trend |

---

## 7. Local Installation & Setup

### Prerequisites
- Java 21 (JDK 21) & Maven 3.9+
- Node.js 20+ & npm
- A Supabase project

### Step 1: Configure Supabase
1. Create a project in [Supabase](https://supabase.com).
2. Open the **SQL Editor** and run [`supabase/schema.sql`](supabase/schema.sql).
3. Create the restricted `app_user` role (see Section 5 of `supabase/schema.sql`).
4. Copy your Project URL, Anon Key, JWKS URL (`https://<ref>.supabase.co/auth/v1/.well-known/jwks.json`), and PostgreSQL JDBC connection details.

### Step 2: Environment Variables
Copy `.env.example` to `.env` (for local reference) and set variables in your terminal / IDE:
- Frontend (`frontend/.env`): `VITE_SUPABASE_URL`, `VITE_SUPABASE_ANON_KEY`, `VITE_API_BASE_URL=/api`
- Backend: `SUPABASE_URL`, `SUPABASE_ANON_KEY`, `SUPABASE_JWKS_URL`, `SUPABASE_DB_URL`, `SUPABASE_DB_USER`, `SUPABASE_DB_PASSWORD`, `CORS_ALLOWED_ORIGINS=http://localhost:5173`

### Step 3: Run Backend
```bash
cd PersonalExpenseTracker/backend
mvn spring-boot:run
```
The API starts on `http://localhost:8080`.

### Step 4: Run Frontend
```bash
cd PersonalExpenseTracker/frontend
npm install
npm run dev
```
The Vite dev server starts on `http://localhost:5173` and proxies `/api` requests to `http://localhost:8080`.

---

## 8. Deployment (Backend on Render + Frontend on Vercel)

### Step A — Deploy Backend on Render
1. Push `PersonalExpenseTracker` to GitHub.
2. In [Render](https://render.com), create a **New Web Service** (or **Blueprint** using [`render.yaml`](render.yaml)):
   - **Runtime**: Docker
   - **Root Directory**: `backend` (or `PersonalExpenseTracker/backend` if repo root is parent)
   - **Dockerfile Path**: `./Dockerfile`
   - **Health Check Path**: `/api/health`
3. Add the backend environment variables from [`.env.example`](.env.example):
   - `SUPABASE_URL`, `SUPABASE_ANON_KEY`, `SUPABASE_JWKS_URL`
   - `SUPABASE_DB_URL`, `SUPABASE_DB_USER`, `SUPABASE_DB_PASSWORD`
   - `CORS_ALLOWED_ORIGINS` (set to your Vercel frontend URL, e.g. `https://your-app.vercel.app`)
4. Deploy and copy your Render URL (e.g. `https://personal-expense-tracker-api.onrender.com`).

### Step B — Deploy Frontend on Vercel
1. In [Vercel](https://vercel.com), import the same GitHub repository.
2. Set **Root Directory** to `frontend` (or `PersonalExpenseTracker/frontend`).
   - Vercel automatically detects Vite and uses [`frontend/vercel.json`](frontend/vercel.json) for SPA routing.
3. Add the frontend environment variables:
   - `VITE_SUPABASE_URL`
   - `VITE_SUPABASE_ANON_KEY`
   - `VITE_API_BASE_URL=https://personal-expense-tracker-api.onrender.com/api`
4. Deploy, then ensure your Vercel URL is included in Render's `CORS_ALLOWED_ORIGINS`.

---

## 9. Testing Instructions

- **Backend unit tests**:
  ```bash
  cd PersonalExpenseTracker/backend
  mvn test
  ```
- **Frontend production build check**:
  ```bash
  cd PersonalExpenseTracker/frontend
  npm run build
  ```
- **Security & Isolation verification**:
  - Register two separate users, create transactions for User A, and verify User B cannot read, update, or delete User A's records via `/api/transactions/{id}` or direct SQL queries under `app_user`.
  - Verify unauthenticated or expired JWT requests to `/api/transactions` return `401 Unauthorized`.
