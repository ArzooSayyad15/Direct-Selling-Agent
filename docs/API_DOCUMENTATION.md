# REST API Documentation — Direct Agent DSA

Base URL: `http://localhost:8080`

Authentication: Stateless **Bearer JWT** (`Authorization: Bearer <token>`). Passwords are hashed using **BCrypt** and never returned in any API response.

---

## 1. Authentication APIs (`/api/auth`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/login` | Public | Unified login for Admin, Agent, or Customer (`identifier`, `password`, optional `role`) |
| POST | `/api/auth/admin/login` | Public | Admin-specific login |
| POST | `/api/auth/agent/login` | Public | Agent-specific login |
| POST | `/api/auth/customer/login` | Public | Customer-specific login |
| POST | `/api/auth/agent/register` | Public | Self-register a new DSA Agent |
| POST | `/api/auth/customer/register` | Public | Self-register a new Customer |
| GET | `/api/auth/me` | Authenticated | Return current logged-in user summary |
| POST | `/api/auth/logout` | Authenticated | Stateless logout acknowledgment |

---

## 2. Agent Management APIs (`/api/agents`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/agents` | ADMIN | List & search agents (`?keyword=...&status=ACTIVE`) |
| GET | `/api/agents/me` | AGENT | Get logged-in agent's profile |
| GET | `/api/agents/{id}` | ADMIN, AGENT (self) | Get agent details by ID |
| POST | `/api/agents` | ADMIN | Create a new DSA agent |
| PUT | `/api/agents/{id}` | ADMIN, AGENT (self) | Update agent details (only Admin can change `commissionRate` & `status`) |
| DELETE | `/api/agents/{id}` | ADMIN | Delete an agent |

---

## 3. Customer Management APIs (`/api/customers`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/customers` | ADMIN, AGENT, CUSTOMER | List & search customers (`?keyword=...&agentId=...`) |
| GET | `/api/customers/me` | CUSTOMER | Get logged-in customer's profile |
| GET | `/api/customers/{id}` | ADMIN, AGENT, CUSTOMER (self) | Get customer by ID |
| POST | `/api/customers` | ADMIN, AGENT | Create customer (auto-assigns logged-in agent if created by Agent) |
| PUT | `/api/customers/{id}` | ADMIN, AGENT, CUSTOMER (self) | Update customer personal, contact, and employment details |
| DELETE | `/api/customers/{id}` | ADMIN, AGENT (assigned) | Delete customer |

---

## 4. Loan Product APIs (`/api/loan-products`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/loan-products` | Public | List loan products (`?activeOnly=true` optional) |
| GET | `/api/loan-products/{id}` | Public | Get loan product details |
| POST | `/api/loan-products` | ADMIN | Create a new loan product |
| PUT | `/api/loan-products/{id}` | ADMIN | Update a loan product |
| DELETE | `/api/loan-products/{id}` | ADMIN | Delete a loan product |

---

## 5. Loan Application APIs (`/api/applications`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/applications` | ADMIN, AGENT, CUSTOMER | Search/filter applications (`keyword`, `status`, `agentId`, `productId`, `customerId`) |
| GET | `/api/applications/{id}` | ADMIN, AGENT (assigned), CUSTOMER (own) | Get full application details |
| POST | `/api/applications` | ADMIN, AGENT, CUSTOMER | Submit application with auto-calculated EMI & validation |
| PUT | `/api/applications/{id}` | ADMIN, AGENT (assigned), CUSTOMER (own) | Update application amount, tenure, purpose, remarks |
| PATCH / PUT | `/api/applications/{id}/status` | ADMIN, AGENT (limited), CUSTOMER (cancel) | Update status (`SUBMITTED`, `UNDER_REVIEW`, `DOCUMENT_PENDING`, `APPROVED`, `REJECTED`, `DISBURSED`, `CANCELLED`) & assign `agentId`. Auto-generates commission on `APPROVED`/`DISBURSED` |
| DELETE | `/api/applications/{id}` | ADMIN | Delete an application |

---

## 6. Document Management APIs (`/api/documents`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/documents/upload` | ADMIN, AGENT, CUSTOMER | Multipart upload (`applicationId`, `documentType`, `file` ≤ 5 MB, PDF/PNG/JPG/TXT/DOC/DOCX) |
| GET | `/api/documents` | ADMIN, AGENT, CUSTOMER | List documents (optionally filtered by `?applicationId=`) |
| GET | `/api/documents/{id}/download` | ADMIN, AGENT, CUSTOMER | Download uploaded file |
| PATCH / PUT | `/api/documents/{id}/verify` | ADMIN, AGENT | Update verification status (`UPLOADED`, `VERIFIED`, `REJECTED`) |
| DELETE | `/api/documents/{id}` | ADMIN, AGENT, CUSTOMER | Delete document |

---

## 7. Commission Management APIs (`/api/commissions`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/commissions` | ADMIN, AGENT (own) | List commissions (`?agentId=...&status=PENDING\|PAID`) |
| GET | `/api/commissions/summary` | ADMIN, AGENT (own) | Agent-wise commission summary totals |
| GET | `/api/commissions/{id}` | ADMIN, AGENT (own) | Get commission record |
| POST | `/api/commissions/calculate/{applicationId}` | ADMIN | Calculate/retrieve commission for an approved/disbursed application |
| PUT / PATCH | `/api/commissions/{id}/pay` | ADMIN | Mark pending commission as `PAID` with timestamp |

---

## 8. Dashboard & Reports APIs (`/api/dashboard`, `/api/reports`)

| Method | Endpoint | Access | Description |
|---|---|---|---|
| GET | `/api/dashboard/admin` | ADMIN | Executive KPIs, status/product chart series, recent applications |
| GET | `/api/dashboard/agent` | AGENT, ADMIN | Agent KPIs, assigned applications, commission summary |
| GET | `/api/dashboard/customer` | CUSTOMER, ADMIN | Customer application metrics & history |
| GET | `/api/reports/summary` | ADMIN | Full executive overview + agent performance breakdown |
