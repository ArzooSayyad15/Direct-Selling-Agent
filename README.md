# Direct Agent DSA – Bank Loan Service Management System

A complete, full-stack academic banking & Direct Selling Agent (DSA) loan origination platform built with **Java 17, Spring Boot 3.x, Spring Security (BCrypt + JWT), Spring Data JPA, Hibernate, MySQL 8, Bootstrap 5, and Chart.js**.

---

## Key Features
- **Admin Module**: Executive dashboard, analytics & CSV/printable reports, manage DSA agents, customers, loan products, loan applications, status approvals, document verification, and commission payouts.
- **DSA Agent Module**: Self-registration & login, profile management, customer CRUD & search, submit loan applications with live EMI preview, track assigned applications, upload documents, and view commission ledger.
- **Customer Module**: Registration & login, personal/contact/employment profile management, apply for loans, upload demonstration documents, and track real-time application status.
- **Loan Product Catalog**: Personal Loan, Home Loan, Car Loan, Education Loan, and Business Loan (plus Admin CRUD).
- **Commission Engine**: Automatic illustrative commission calculation when an application reaches `APPROVED` or `DISBURSED`, with Pending/Paid tracking and agent-wise summaries.
- **Document Management**: Secure upload validation (file extension & size ≤ 5 MB) for demonstration files.

---

## Project Structure

```
DirectAgentDSA/
├── pom.xml
├── README.md
├── PROJECT_REPORT.md
├── database/
│   └── direct_agent_dsa.sql
├── postman/
│   └── DirectAgentDSA.postman_collection.json
├── docs/
│   ├── ER_DIAGRAM.md
│   └── API_DOCUMENTATION.md
└── src/
    ├── main/
    │   ├── java/com/directagent/dsa/
    │   │   ├── DirectAgentDsaApplication.java
    │   │   ├── config/
    │   │   ├── controller/
    │   │   ├── dto/
    │   │   ├── entity/
    │   │   ├── exception/
    │   │   ├── repository/
    │   │   ├── security/
    │   │   └── service/
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    │           ├── index.html, login.html
    │           ├── admin-dashboard.html, agent-dashboard.html, customer-dashboard.html
    │           ├── agents.html, agent-profile.html, customers.html
    │           ├── loan-products.html, add-application.html
    │           ├── applications.html, application-details.html
    │           ├── documents.html, commissions.html, reports.html
    │           ├── css/styles.css
    │           └── js/app.js
    └── test/
        ├── java/com/directagent/dsa/
        └── resources/application-test.properties
```

---

## Setup & Running Instructions

### 1. Install & Configure MySQL 8
1. Install **MySQL Community Server 8.x** and **MySQL Workbench**.
2. Start the MySQL Windows service (`MySQL80`) and note your `root` password.

### 2. Execute SQL Script in MySQL Workbench
1. Open **MySQL Workbench** and connect to `localhost:3306`.
2. Go to **File → Open SQL Script...** and select `database/direct_agent_dsa.sql`.
3. Click the **Execute (⚡)** icon to create database `direct_agent_dsa`, all 7 tables, and fictional demo seed data.

### 3. Update `application.properties`
Open `src/main/resources/application.properties` and replace `CHANGE_ME` with your local MySQL password:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/direct_agent_dsa
spring.datasource.username=root
spring.datasource.password=YOUR_LOCAL_MYSQL_PASSWORD
server.port=8080
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```
> **Security Note:** Never commit real production credentials into source control.

### 4. Import into Spring Tool Suite (STS) / Eclipse
1. Open **Spring Tool Suite (STS)**.
2. Click **File → Import → Maven → Existing Maven Projects → Next**.
3. Browse to the `DirectAgentDSA` root folder (containing `pom.xml`) and click **Finish**.
4. Wait for Maven dependencies to download.
5. Right-click `DirectAgentDsaApplication.java` → **Run As → Spring Boot App**.

### 5. Open in Visual Studio Code
1. Install **Extension Pack for Java** and **Spring Boot Extension Pack** in VS Code.
2. Open the `DirectAgentDSA` folder (`File → Open Folder`).
3. Wait for the Java Language Server & Maven project import to finish, then click **Run** above `main()` in `DirectAgentDsaApplication.java` (or run `mvn spring-boot:run` in the terminal).

### 6. Open Frontend in Browser
Navigate to:
- **Login & Registration:** `http://localhost:8080/login.html` (or `http://localhost:8080/`)

### 7. Test APIs with Postman
1. Open Postman → **Import** → select `postman/DirectAgentDSA.postman_collection.json`.
2. Run **1. Auth → Admin Login** first; its test script automatically stores the Bearer JWT into `{{token}}` for subsequent endpoints.

---

## Demo Accounts (Fictional Data Only)

> **Note:** Demo passwords are stored as BCrypt hashes in `database/direct_agent_dsa.sql` and are intentionally omitted from repository files. Ask the project owner for demo passwords when needed, or register a new Agent / Customer account via the UI.

| Role | Identifier / Email |
|---|---|
| **Admin** | `admin` (or `admin@directagentdsa.demo`) |
| **Admin (Manager)** | `manager` (or `manager@directagentdsa.demo`) |
| **DSA Agent 1** | `rohan.agent@directagentdsa.demo` |
| **DSA Agent 2** | `meera.agent@directagentdsa.demo` |
| **DSA Agent 3** | `siddharth.agent@directagentdsa.demo` |
| **Customer 1** | `aarav.customer@directagentdsa.demo` |
| **Customer 2** | `priya.customer@directagentdsa.demo` |
