# Entity-Relationship (ER) Diagram — Direct Agent DSA

## 1. Visual ER Diagram (Mermaid)

```mermaid
erDiagram
    ADMIN {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR password
        VARCHAR phone
        VARCHAR role
        BOOLEAN active
        DATETIME created_at
        DATETIME updated_at
    }

    AGENTS {
        BIGINT id PK
        VARCHAR agent_code UK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR password
        VARCHAR phone
        VARCHAR city
        VARCHAR state
        VARCHAR branch_name
        DECIMAL commission_rate
        VARCHAR status
        VARCHAR role
        DATETIME created_at
        DATETIME updated_at
    }

    CUSTOMERS {
        BIGINT id PK
        VARCHAR customer_code UK
        VARCHAR full_name
        VARCHAR email UK
        VARCHAR password
        VARCHAR phone
        DATE date_of_birth
        VARCHAR address
        VARCHAR city
        VARCHAR state
        VARCHAR pincode
        VARCHAR id_document_ref
        VARCHAR employment_type
        VARCHAR employer_name
        DECIMAL monthly_income
        BIGINT agent_id FK
        VARCHAR role
        DATETIME created_at
        DATETIME updated_at
    }

    LOAN_PRODUCTS {
        BIGINT id PK
        VARCHAR product_code UK
        VARCHAR loan_name UK
        VARCHAR category
        TEXT description
        DECIMAL min_amount
        DECIMAL max_amount
        DECIMAL interest_rate
        INT min_tenure_months
        INT max_tenure_months
        DECIMAL processing_fee_percent
        TEXT eligibility_criteria
        DECIMAL commission_percentage
        BOOLEAN active
        DATETIME created_at
        DATETIME updated_at
    }

    LOAN_APPLICATIONS {
        BIGINT id PK
        VARCHAR application_number UK
        BIGINT customer_id FK
        BIGINT agent_id FK
        BIGINT loan_product_id FK
        DECIMAL requested_amount
        INT tenure_months
        DECIMAL interest_rate
        DECIMAL estimated_emi
        VARCHAR purpose
        VARCHAR status
        TEXT remarks
        DATE applied_date
        DATE reviewed_date
        DATE disbursed_date
        DATETIME created_at
        DATETIME updated_at
    }

    DOCUMENTS {
        BIGINT id PK
        BIGINT loan_application_id FK
        VARCHAR document_type
        VARCHAR file_name
        VARCHAR stored_file_name
        VARCHAR content_type
        BIGINT file_size
        VARCHAR file_path
        VARCHAR verification_status
        VARCHAR uploaded_by
        DATETIME uploaded_at
    }

    COMMISSIONS {
        BIGINT id PK
        BIGINT loan_application_id FK
        BIGINT agent_id FK
        DECIMAL loan_amount
        DECIMAL commission_percentage
        DECIMAL commission_amount
        VARCHAR status
        VARCHAR remarks
        DATETIME calculated_at
        DATETIME paid_at
        DATETIME created_at
        DATETIME updated_at
    }

    AGENTS ||--o{ CUSTOMERS : "onboards / manages"
    AGENTS ||--o{ LOAN_APPLICATIONS : "assigned to"
    CUSTOMERS ||--o{ LOAN_APPLICATIONS : "submits"
    LOAN_PRODUCTS ||--o{ LOAN_APPLICATIONS : "applied for"
    LOAN_APPLICATIONS ||--o{ DOCUMENTS : "attaches"
    LOAN_APPLICATIONS ||--o| COMMISSIONS : "generates"
    AGENTS ||--o{ COMMISSIONS : "earns"
```

## 2. Relationship Cardinality Summary

| Relationship | Cardinality | Foreign Key | Referential Action |
|---|---|---|---|
| `agents` → `customers` | 1 : N (Optional) | `customers.agent_id` | `ON DELETE SET NULL` |
| `customers` → `loan_applications` | 1 : N (Mandatory) | `loan_applications.customer_id` | `ON DELETE RESTRICT` |
| `agents` → `loan_applications` | 1 : N (Optional) | `loan_applications.agent_id` | `ON DELETE SET NULL` |
| `loan_products` → `loan_applications` | 1 : N (Mandatory) | `loan_applications.loan_product_id` | `ON DELETE RESTRICT` |
| `loan_applications` → `documents` | 1 : N (Mandatory) | `documents.loan_application_id` | `ON DELETE CASCADE` |
| `loan_applications` → `commissions` | 1 : 0..1 (Unique) | `commissions.loan_application_id` | `ON DELETE CASCADE` |
| `agents` → `commissions` | 1 : N (Mandatory) | `commissions.agent_id` | `ON DELETE RESTRICT` |
