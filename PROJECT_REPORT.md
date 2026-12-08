# Academic Project Report
# Direct Agent DSA – Bank Loan Service Management System

**Submitted in partial fulfillment of the requirements for the Degree of Bachelor of Engineering / Bachelor of Technology in Computer Science & Engineering**

---

## 1. Abstract
Financial institutions rely heavily on Direct Selling Agents (DSAs) to expand retail and commercial lending reach. In traditional DSA operations, customer onboarding, document collection, loan application tracking, and agent commission calculation are fragmented across spreadsheets, emails, and manual branch follow-ups. **Direct Agent DSA – Bank Loan Service Management System** is a full-stack web application designed using **Java 17, Spring Boot 3.x, Spring Security, Spring Data JPA, Hibernate, MySQL 8, and Bootstrap 5**. The system unifies Bank Administrators, DSA Agents, and Customers onto a single role-based platform with secure BCrypt + JWT authentication, automated EMI computation, seven-stage loan lifecycle tracking, validated demonstration document management, automated illustrative commission calculations, and real-time analytics dashboards.

---

## 2. Introduction
Retail banking growth depends on efficient loan origination pipelines covering Personal, Home, Car, Education, and Business loans. A Direct Selling Agent (DSA) acts as an authorized intermediary connecting prospective borrowers with banking institutions. Building a centralized digital portal eliminates manual handoffs, improves transparency for applicants, enforces strict role-based security, and gives bank administrators complete visibility over branch performance and agent commissions.

---

## 3. Problem Statement
Conventional DSA loan sourcing suffers from the following operational challenges:
1. **Fragmented Tracking:** Loan applications submitted via emails or paper forms lack real-time status visibility (`SUBMITTED` to `DISBURSED`).
2. **Manual Commission Errors:** Computing percentage-based DSA payouts manually across hundreds of applications leads to reconciliation delays and disputes.
3. **Unstructured Document Handling:** Supporting KYC and income files lack centralized metadata tracking, type validation, and verification status.
4. **Weak Access Controls:** Shared spreadsheets expose sensitive customer records without proper role isolation between Admin, Agents, and Customers.

---

## 4. Objectives
- Design and implement a modular, layered Spring Boot 3.x RESTful backend with clean separation of concerns (`entity`, `repository`, `service`, `controller`, `dto`, `security`, `exception`).
- Provide dedicated functional portals for **Bank Admins**, **DSA Agents**, and **Customers**.
- Enforce secure authentication and authorization using **BCrypt password hashing** and **stateless HMAC-SHA256 JWT** tokens.
- Automate monthly **EMI estimation** and **illustrative DSA commission calculation** upon loan approval/disbursement.
- Build an intuitive, responsive banking UI using **Bootstrap 5** and **Chart.js**.
- Maintain a normalized **MySQL 8** relational database (`direct_agent_dsa`) with fictional demonstration data.

---

## 5. Existing System vs. Proposed System

| Dimension | Existing Manual / Legacy System | Proposed Direct Agent DSA System |
|---|---|---|
| **Customer Onboarding** | Paper forms & spreadsheets | Digital customer registry with search & agent mapping |
| **Application Tracking** | Phone calls to branch officers | Live 7-stage status stepper (`SUBMITTED` → `DISBURSED`) |
| **EMI & Eligibility** | Manual calculator lookups | Instant product range validation & live EMI calculation |
| **Document Verification** | Email attachments with no audit trail | Validated upload (type & size ≤ 5 MB) with verification states |
| **Commission Payouts** | End-of-month manual Excel sheets | Auto-calculated commissions with Pending/Paid settlement ledger |
| **Reporting** | Static monthly PDF summaries | Real-time KPI cards, interactive charts, CSV export & print |

---

## 6. Software & Hardware Requirements

### Software Requirements
- **Operating System:** Windows 10/11, Linux, or macOS
- **JDK:** Java 17 (LTS)
- **Backend Framework:** Spring Boot 3.2.5 (Spring MVC, Spring Data JPA, Hibernate, Spring Security, Bean Validation)
- **Build Tool:** Apache Maven 3.8+
- **Database:** MySQL 8.0+ & MySQL Workbench
- **Frontend:** HTML5, CSS3, ES6 JavaScript, Bootstrap 5.3, Bootstrap Icons, Chart.js 4.x
- **IDEs:** Spring Tool Suite (STS), Eclipse, IntelliJ IDEA, or VS Code
- **API Testing:** Postman / JUnit 5 + Spring MockMvc

### Hardware Requirements
- **Processor:** Intel Core i3 / AMD Ryzen 3 or higher
- **RAM:** Minimum 8 GB recommended
- **Storage:** 2 GB free disk space

---

## 7. System Modules

1. **Admin Module:** Admin login/logout, executive dashboard with charts, full CRUD over DSA agents, customers, loan products, applications, document verification, commission payouts, and performance reports.
2. **Agent Module:** Self-registration and login, profile management, customer onboarding/CRUD/search, loan application submission, status tracking on assigned applications, and commission earnings ledger.
3. **Customer Module:** Self-registration and login, personal/contact/employment profile updates, browsing loan products, submitting loan applications, uploading demo documents, and tracking application status.
4. **Loan Product Module:** Pre-configured catalog of 5 core loan categories (Personal, Home, Car, Education, Business) with amount bounds, tenure bounds, interest rates, processing fees, and eligibility criteria.
5. **Loan Application Module:** Application creation with live EMI calculation, keyword/status/product filtering, agent assignment, and 7-stage lifecycle tracking (`SUBMITTED`, `UNDER_REVIEW`, `DOCUMENT_PENDING`, `APPROVED`, `REJECTED`, `DISBURSED`, `CANCELLED`).
6. **Document Management Module:** Demonstration file upload with extension & 5 MB size checks, application association, download, and `UPLOADED` / `VERIFIED` / `REJECTED` status workflow.
7. **Commission Module:** Automatic calculation of illustrative agent commission (`requestedAmount × commissionRate / 100`) upon approval/disbursement, Pending/Paid settlement tracking, and agent-wise summary aggregation.

---

## 8. System Architecture

The application follows a **3-Tier Layered Architecture**:

```
┌─────────────────────────────────────────────────────────────┐
│               Presentation Layer (Frontend)                 │
│     HTML5 + CSS3 + Bootstrap 5 + Vanilla JS + Chart.js      │
└───────────────────────────┬─────────────────────────────────┘
                            │ HTTPS / REST JSON + Bearer JWT
┌───────────────────────────▼─────────────────────────────────┐
│               Application Layer (Spring Boot 3)             │
│  Security Filter (JWT + RBAC) → Controllers → DTOs          │
│  → Business Services → GlobalExceptionHandler               │
└───────────────────────────┬─────────────────────────────────┘
                            │ Spring Data JPA / Hibernate
┌───────────────────────────▼─────────────────────────────────┐
│                Persistence Layer (MySQL 8)                  │
│   admin | agents | customers | loan_products |              │
│   loan_applications | documents | commissions               │
└─────────────────────────────────────────────────────────────┘
```

---

## 9. ER Diagram & Database Design

Database Name: `direct_agent_dsa`

- **`admin`**: Stores administrator login credentials (`username`, `email`, BCrypt `password`, `role`, `active`).
- **`agents`**: Stores DSA profiles (`agent_code`, `email`, BCrypt `password`, `branch_name`, `commission_rate`, `status`).
- **`customers`**: Stores borrower profiles, employment type, monthly income, fictional `id_document_ref`, and optional FK `agent_id`.
- **`loan_products`**: Stores lending product definitions (`min_amount`, `max_amount`, `interest_rate`, `min_tenure_months`, `max_tenure_months`, `processing_fee_percent`, `eligibility_criteria`).
- **`loan_applications`**: Links `customer_id`, optional `agent_id`, and `loan_product_id` with `requested_amount`, `estimated_emi`, `status`, `remarks`, and lifecycle dates.
- **`documents`**: Stores demonstration file metadata linked via `loan_application_id` (`ON DELETE CASCADE`).
- **`commissions`**: One-to-one with `loan_application_id` and many-to-one with `agent_id`, tracking `commission_percentage`, `commission_amount`, `status` (`PENDING`/`PAID`), and `paid_at`.

See [docs/ER_DIAGRAM.md](docs/ER_DIAGRAM.md) for the complete Mermaid ER diagram and cardinality table.

---

## 10. Testing Strategy

1. **Automated Unit & Integration Tests (`src/test/java`)**:
   - JUnit 5 + Spring Boot `MockMvc` tests covering authentication (Admin/Agent/Customer login, BCrypt verification, registration), role-based authorization (`401`/`403`), agent & customer CRUD, loan product validation, loan application creation & EMI calculation, status updates triggering automatic commission generation, and dashboard statistics.
2. **API Testing via Postman**:
   - Verified using `postman/DirectAgentDSA.postman_collection.json` covering end-to-end REST requests and JSON schema checks.
3. **UI Integration Testing**:
   - All 14 HTML screens invoke live `/api/**` endpoints with JWT Bearer headers and handle validation/error responses gracefully.

---

## 11. Step-by-Step Deployment & Execution Guide
1. **Install MySQL 8** and start the MySQL Server service.
2. **Execute `database/direct_agent_dsa.sql`** in MySQL Workbench (`File → Open SQL Script → Execute`).
3. **Import into STS** via `File → Import → Maven → Existing Maven Projects`.
4. **Open in VS Code** using `File → Open Folder` with Java & Spring Boot extensions installed.
5. **Update `src/main/resources/application.properties`** by replacing `CHANGE_ME` with your MySQL root password.
6. **Run `DirectAgentDsaApplication.java`** as a Spring Boot App.
7. **Open `http://localhost:8080/login.html`** in your browser and sign in with the demo credentials.
8. **Import `postman/DirectAgentDSA.postman_collection.json`** into Postman to exercise all REST APIs.

---

## 12. Conclusion
**Direct Agent DSA – Bank Loan Service Management System** successfully demonstrates an enterprise-style banking loan origination and DSA commission platform. By combining Spring Boot 3.x, Spring Security, Hibernate/MySQL 8, and a responsive Bootstrap 5 dashboard, the system resolves real-world bottlenecks in multi-party loan processing while maintaining clean architecture and strong security boundaries.

---

## 13. Future Scope
- Integration with automated credit-bureau scoring APIs (mocked or sandboxed).
- Email/SMS notifications on application status transitions.
- Multi-tier commission slabs based on monthly disbursement targets.
- Cloud object storage (AWS S3 / Azure Blob) for uploaded loan documents.
- Exportable PDF sanction letters and commission payout invoices.
