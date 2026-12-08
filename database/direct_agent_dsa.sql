-- ============================================================================
-- Direct Agent DSA - Bank Loan Service Management System
-- MySQL 8 Database Schema & Fictional Demonstration Seed Data
-- ============================================================================
-- Demo Passwords (all BCrypt hashed):
--   Admin accounts   : Admin@123
--   Agent accounts   : Agent@123
--   Customer accounts: Customer@123
-- NOTE: All data below is strictly fictional for academic demonstration only.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS direct_agent_dsa
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE direct_agent_dsa;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS commissions;
DROP TABLE IF EXISTS documents;
DROP TABLE IF EXISTS loan_applications;
DROP TABLE IF EXISTS loan_products;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS agents;
DROP TABLE IF EXISTS admin;
SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- 1. Table: admin
-- ----------------------------------------------------------------------------
CREATE TABLE admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_admin_username (username),
    INDEX idx_admin_email (email)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. Table: agents
-- ----------------------------------------------------------------------------
CREATE TABLE agents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    agent_code VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    city VARCHAR(80),
    state VARCHAR(80),
    branch_name VARCHAR(120),
    commission_rate DECIMAL(5,2) NOT NULL DEFAULT 1.50,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    role VARCHAR(20) NOT NULL DEFAULT 'AGENT',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_agent_code (agent_code),
    INDEX idx_agent_email (email),
    INDEX idx_agent_status (status)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. Table: customers
-- ----------------------------------------------------------------------------
CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_code VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    date_of_birth DATE,
    address VARCHAR(255),
    city VARCHAR(80),
    state VARCHAR(80),
    pincode VARCHAR(12),
    id_document_ref VARCHAR(50),
    employment_type VARCHAR(30) NOT NULL DEFAULT 'SALARIED',
    employer_name VARCHAR(150),
    monthly_income DECIMAL(15,2) DEFAULT 0.00,
    agent_id BIGINT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_customer_agent FOREIGN KEY (agent_id) REFERENCES agents(id) ON DELETE SET NULL,
    INDEX idx_customer_code (customer_code),
    INDEX idx_customer_email (email),
    INDEX idx_customer_phone (phone),
    INDEX idx_customer_agent (agent_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. Table: loan_products
-- ----------------------------------------------------------------------------
CREATE TABLE loan_products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_code VARCHAR(30) NOT NULL UNIQUE,
    loan_name VARCHAR(120) NOT NULL UNIQUE,
    category VARCHAR(60) NOT NULL,
    description TEXT NOT NULL,
    min_amount DECIMAL(15,2) NOT NULL,
    max_amount DECIMAL(15,2) NOT NULL,
    interest_rate DECIMAL(5,2) NOT NULL,
    min_tenure_months INT NOT NULL,
    max_tenure_months INT NOT NULL,
    processing_fee_percent DECIMAL(5,2) NOT NULL,
    eligibility_criteria TEXT NOT NULL,
    commission_percentage DECIMAL(5,2) NOT NULL DEFAULT 1.50,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_product_code (product_code),
    INDEX idx_product_active (active)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. Table: loan_applications
-- ----------------------------------------------------------------------------
CREATE TABLE loan_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_number VARCHAR(30) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    agent_id BIGINT NULL,
    loan_product_id BIGINT NOT NULL,
    requested_amount DECIMAL(15,2) NOT NULL,
    tenure_months INT NOT NULL,
    interest_rate DECIMAL(5,2) NOT NULL,
    estimated_emi DECIMAL(15,2),
    purpose VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    remarks TEXT,
    applied_date DATE NOT NULL,
    reviewed_date DATE NULL,
    disbursed_date DATE NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_app_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT,
    CONSTRAINT fk_app_agent FOREIGN KEY (agent_id) REFERENCES agents(id) ON DELETE SET NULL,
    CONSTRAINT fk_app_product FOREIGN KEY (loan_product_id) REFERENCES loan_products(id) ON DELETE RESTRICT,
    INDEX idx_app_number (application_number),
    INDEX idx_app_status (status),
    INDEX idx_app_customer (customer_id),
    INDEX idx_app_agent (agent_id),
    INDEX idx_app_product (loan_product_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. Table: documents
-- ----------------------------------------------------------------------------
CREATE TABLE documents (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_application_id BIGINT NOT NULL,
    document_type VARCHAR(30) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    stored_file_name VARCHAR(255) NOT NULL,
    content_type VARCHAR(100) NOT NULL,
    file_size BIGINT NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    verification_status VARCHAR(20) NOT NULL DEFAULT 'UPLOADED',
    uploaded_by VARCHAR(120),
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_doc_application FOREIGN KEY (loan_application_id) REFERENCES loan_applications(id) ON DELETE CASCADE,
    INDEX idx_doc_application (loan_application_id),
    INDEX idx_doc_type (document_type)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. Table: commissions
-- ----------------------------------------------------------------------------
CREATE TABLE commissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_application_id BIGINT NOT NULL UNIQUE,
    agent_id BIGINT NOT NULL,
    loan_amount DECIMAL(15,2) NOT NULL,
    commission_percentage DECIMAL(5,2) NOT NULL,
    commission_amount DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    remarks VARCHAR(255),
    calculated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    paid_at DATETIME NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_comm_application FOREIGN KEY (loan_application_id) REFERENCES loan_applications(id) ON DELETE CASCADE,
    CONSTRAINT fk_comm_agent FOREIGN KEY (agent_id) REFERENCES agents(id) ON DELETE RESTRICT,
    INDEX idx_comm_agent (agent_id),
    INDEX idx_comm_status (status)
) ENGINE=InnoDB;

-- ============================================================================
-- SEED DATA (Fictional Demonstration Records Only)
-- ============================================================================

-- Admins (Password: Admin@123)
INSERT INTO admin (id, username, full_name, email, password, phone, role, active) VALUES
(1, 'admin', 'Vikramaditya Rao', 'admin@directagentdsa.demo', '$2a$10$eAn3tbX9ECcJjc6uOrVS0OXJFuCAGoC//otLw5yvpuFqKCNgLtl6q', '9800000101', 'ADMIN', TRUE),
(2, 'manager', 'Ananya Deshmukh', 'manager@directagentdsa.demo', '$2a$10$eAn3tbX9ECcJjc6uOrVS0OXJFuCAGoC//otLw5yvpuFqKCNgLtl6q', '9800000102', 'ADMIN', TRUE);

-- Agents (Password: Agent@123)
INSERT INTO agents (id, agent_code, full_name, email, password, phone, city, state, branch_name, commission_rate, status, role) VALUES
(1, 'DSA-1001', 'Rohan Kulkarni', 'rohan.agent@directagentdsa.demo', '$2a$10$gNmd0UrcMd0nc0m3hFCBn.iLpYQ0uuZMJvztyeR9XU0q3gWHDmkx2', '9811100001', 'Pune', 'Maharashtra', 'Pune Central Branch', 1.75, 'ACTIVE', 'AGENT'),
(2, 'DSA-1002', 'Meera Nair', 'meera.agent@directagentdsa.demo', '$2a$10$gNmd0UrcMd0nc0m3hFCBn.iLpYQ0uuZMJvztyeR9XU0q3gWHDmkx2', '9811100002', 'Bengaluru', 'Karnataka', 'Indiranagar Hub', 1.50, 'ACTIVE', 'AGENT'),
(3, 'DSA-1003', 'Siddharth Verma', 'siddharth.agent@directagentdsa.demo', '$2a$10$gNmd0UrcMd0nc0m3hFCBn.iLpYQ0uuZMJvztyeR9XU0q3gWHDmkx2', '9811100003', 'Mumbai', 'Maharashtra', 'Andheri West Branch', 1.60, 'ACTIVE', 'AGENT');

-- Customers (Password: Customer@123)
INSERT INTO customers (id, customer_code, full_name, email, password, phone, date_of_birth, address, city, state, pincode, id_document_ref, employment_type, employer_name, monthly_income, agent_id, role) VALUES
(1, 'CUST-1001', 'Aarav Sharma', 'aarav.customer@directagentdsa.demo', '$2a$10$64Rjv2ZI25w9GuLs4M.RYu5z5LlAIu2hE3ck1RxuE5kMW54pwEn26', '9822200001', '1992-05-14', '12 MG Road', 'Pune', 'Maharashtra', '411001', 'DEMO-ID-1001', 'SALARIED', 'BlueSky Tech Pvt Ltd', 85000.00, 1, 'CUSTOMER'),
(2, 'CUST-1002', 'Priya Iyer', 'priya.customer@directagentdsa.demo', '$2a$10$64Rjv2ZI25w9GuLs4M.RYu5z5LlAIu2hE3ck1RxuE5kMW54pwEn26', '9822200002', '1989-11-20', '44 Residency Road', 'Bengaluru', 'Karnataka', '560025', 'DEMO-ID-1002', 'SALARIED', 'CloudWave Systems', 125000.00, 2, 'CUSTOMER'),
(3, 'CUST-1003', 'Kabir Mehta', 'kabir.customer@directagentdsa.demo', '$2a$10$64Rjv2ZI25w9GuLs4M.RYu5z5LlAIu2hE3ck1RxuE5kMW54pwEn26', '9822200003', '1985-03-08', '88 Link Road', 'Mumbai', 'Maharashtra', '400053', 'DEMO-ID-1003', 'BUSINESS', 'Mehta Logistics LLP', 210000.00, 3, 'CUSTOMER'),
(4, 'CUST-1004', 'Neha Joshi', 'neha.customer@directagentdsa.demo', '$2a$10$64Rjv2ZI25w9GuLs4M.RYu5z5LlAIu2hE3ck1RxuE5kMW54pwEn26', '9822200004', '2001-08-22', '21 FC Road', 'Pune', 'Maharashtra', '411004', 'DEMO-ID-1004', 'STUDENT', 'Apex Engineering Institute', 25000.00, 1, 'CUSTOMER'),
(5, 'CUST-1005', 'Devansh Patel', 'devansh.customer@directagentdsa.demo', '$2a$10$64Rjv2ZI25w9GuLs4M.RYu5z5LlAIu2hE3ck1RxuE5kMW54pwEn26', '9822200005', '1990-01-30', '15 SG Highway', 'Ahmedabad', 'Gujarat', '380015', 'DEMO-ID-1005', 'SELF_EMPLOYED', 'Patel Design Studio', 95000.00, 2, 'CUSTOMER');

-- Loan Products (5 standard banking categories)
INSERT INTO loan_products (id, product_code, loan_name, category, description, min_amount, max_amount, interest_rate, min_tenure_months, max_tenure_months, processing_fee_percent, eligibility_criteria, commission_percentage, active) VALUES
(1, 'LP-101', 'Personal Loan', 'Unsecured', 'Flexible unsecured loan for medical, travel, wedding, or personal needs with quick approval.', 50000.00, 2500000.00, 11.25, 12, 60, 1.50, 'Age 21-58 years, minimum monthly income Rs. 25,000, stable employment.', 1.75, TRUE),
(2, 'LP-102', 'Home Loan', 'Secured', 'Long-tenure housing finance for purchasing, constructing, or renovating residential property.', 500000.00, 50000000.00, 8.65, 60, 360, 0.50, 'Age 23-65 years, minimum monthly income Rs. 40,000, clear property title.', 1.25, TRUE),
(3, 'LP-103', 'Car Loan', 'Auto', 'Up to 90% on-road financing for new and pre-owned passenger vehicles.', 100000.00, 10000000.00, 9.40, 12, 84, 1.00, 'Age 21-60 years, minimum monthly income Rs. 30,000, valid driving license.', 1.50, TRUE),
(4, 'LP-104', 'Education Loan', 'Education', 'Comprehensive academic financing covering tuition, hostel, and study expenses in India or abroad.', 100000.00, 7500000.00, 9.85, 24, 180, 0.75, 'Confirmed admission in recognized university/college with co-applicant income.', 1.40, TRUE),
(5, 'LP-105', 'Business Loan', 'Commercial', 'Working capital and expansion term loan for MSMEs, traders, and self-employed professionals.', 200000.00, 20000000.00, 12.50, 12, 84, 2.00, 'Minimum 2 years business vintage, annual turnover Rs. 15 Lakhs+.', 2.00, TRUE);

-- Loan Applications (8 sample records across all 7 statuses)
INSERT INTO loan_applications (id, application_number, customer_id, agent_id, loan_product_id, requested_amount, tenure_months, interest_rate, estimated_emi, purpose, status, remarks, applied_date, reviewed_date, disbursed_date) VALUES
(1, 'APP-2026-0001', 1, 1, 1, 400000.00, 36, 11.25, 13142.89, 'Home interior renovation', 'DISBURSED', 'All KYC verified and funds disbursed.', DATE_SUB(CURDATE(), INTERVAL 25 DAY), DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 18 DAY)),
(2, 'APP-2026-0002', 2, 2, 2, 4500000.00, 240, 8.65, 39476.33, 'Purchase of 3BHK apartment', 'APPROVED', 'Sanction letter issued; disbursement scheduled.', DATE_SUB(CURDATE(), INTERVAL 15 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), NULL),
(3, 'APP-2026-0003', 3, 3, 5, 1800000.00, 48, 12.50, 47843.99, 'Fleet expansion working capital', 'DISBURSED', 'Disbursed to business account.', DATE_SUB(CURDATE(), INTERVAL 30 DAY), DATE_SUB(CURDATE(), INTERVAL 24 DAY), DATE_SUB(CURDATE(), INTERVAL 20 DAY)),
(4, 'APP-2026-0004', 4, 1, 4, 1200000.00, 84, 9.85, 19824.22, 'M.Tech university tuition fees', 'UNDER_REVIEW', 'Co-applicant income assessment in progress.', DATE_SUB(CURDATE(), INTERVAL 7 DAY), DATE_SUB(CURDATE(), INTERVAL 2 DAY), NULL),
(5, 'APP-2026-0005', 5, 2, 3, 950000.00, 60, 9.40, 19905.33, 'Electric SUV purchase', 'DOCUMENT_PENDING', 'Awaiting updated bank statement.', DATE_SUB(CURDATE(), INTERVAL 6 DAY), DATE_SUB(CURDATE(), INTERVAL 1 DAY), NULL),
(6, 'APP-2026-0006', 1, 1, 3, 700000.00, 48, 9.40, 17550.36, 'Compact sedan purchase', 'SUBMITTED', 'Initial application submitted by agent.', DATE_SUB(CURDATE(), INTERVAL 2 DAY), NULL, NULL),
(7, 'APP-2026-0007', 3, 3, 1, 300000.00, 24, 11.25, 14018.43, 'Short term liquidity', 'REJECTED', 'Debt-to-income ratio exceeded policy limit.', DATE_SUB(CURDATE(), INTERVAL 18 DAY), DATE_SUB(CURDATE(), INTERVAL 12 DAY), NULL),
(8, 'APP-2026-0008', 2, 2, 1, 250000.00, 24, 11.25, 11682.03, 'Family vacation loan', 'CANCELLED', 'Customer opted out before verification.', DATE_SUB(CURDATE(), INTERVAL 10 DAY), NULL, NULL);

-- Sample Document Metadata
INSERT INTO documents (id, loan_application_id, document_type, file_name, stored_file_name, content_type, file_size, file_path, verification_status, uploaded_by) VALUES
(1, 1, 'IDENTITY_PROOF', 'demo_id_aarav.pdf', 'demo_id_aarav.pdf', 'application/pdf', 245760, './uploads/demo_id_aarav.pdf', 'VERIFIED', 'rohan.agent@directagentdsa.demo'),
(2, 1, 'INCOME_PROOF', 'demo_salary_aarav.pdf', 'demo_salary_aarav.pdf', 'application/pdf', 312000, './uploads/demo_salary_aarav.pdf', 'VERIFIED', 'rohan.agent@directagentdsa.demo'),
(3, 2, 'PROPERTY_DOCS', 'demo_property_agreement_priya.pdf', 'demo_property_agreement_priya.pdf', 'application/pdf', 524288, './uploads/demo_property_agreement_priya.pdf', 'VERIFIED', 'meera.agent@directagentdsa.demo'),
(4, 4, 'EDUCATION_DOCS', 'demo_admission_letter_neha.pdf', 'demo_admission_letter_neha.pdf', 'application/pdf', 184320, './uploads/demo_admission_letter_neha.pdf', 'UPLOADED', 'neha.customer@directagentdsa.demo');

-- Sample Commission Records
INSERT INTO commissions (id, loan_application_id, agent_id, loan_amount, commission_percentage, commission_amount, status, remarks, calculated_at, paid_at) VALUES
(1, 1, 1, 400000.00, 1.75, 7000.00, 'PAID', 'Settled in monthly DSA payout cycle', DATE_SUB(NOW(), INTERVAL 18 DAY), DATE_SUB(NOW(), INTERVAL 10 DAY)),
(2, 2, 2, 4500000.00, 1.50, 67500.00, 'PENDING', 'Pending disbursement confirmation', DATE_SUB(NOW(), INTERVAL 5 DAY), NULL),
(3, 3, 3, 1800000.00, 1.60, 28800.00, 'PAID', 'Settled via NEFT demonstration batch', DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY));
