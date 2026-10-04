-- ============================================================
-- BankEase — Database Schema
-- ============================================================
-- CUSTOMER and ACCOUNT match exactly what Person 1's DAOs
-- (CustomerDAO.java, AccountDAO.java) already query against.
-- TRANSACTION is Person 2's new table, added on top.
--
-- Run this ONCE against a fresh `bankease` database before
-- either of you runs the application.
-- ============================================================

-- WARNING: this wipes any existing bankease database and all its data
-- every time this script runs. That's intentional for now, so the
-- script can be re-run cleanly during setup. Once you have real test
-- data you want to keep, remove the DROP DATABASE line below.
DROP DATABASE IF EXISTS bankease;
CREATE DATABASE bankease;
USE bankease;

-- ------------------------------------------------------------
-- CUSTOMER
-- Owned by Person 1. Columns match CustomerDAO exactly:
-- customer_id, name, phone, email, address, password
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS customer (
    customer_id   INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100)  NOT NULL,
    phone         VARCHAR(20)   NOT NULL,
    email         VARCHAR(100)  NOT NULL,
    address       VARCHAR(255),
    password      VARCHAR(255)  NOT NULL,  -- stores a BCrypt hash, never plaintext

    CONSTRAINT uq_customer_email UNIQUE (email),
    CONSTRAINT uq_customer_phone UNIQUE (phone)
);

-- ------------------------------------------------------------
-- ACCOUNT
-- Owned by Person 1. Columns match AccountDAO exactly:
-- account_id, customer_id, account_type, balance, status, created_at
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS account (
    account_id    INT AUTO_INCREMENT PRIMARY KEY,
    customer_id   INT NOT NULL,
    account_type  VARCHAR(20)    NOT NULL,   -- 'SAVINGS' or 'CURRENT'
    balance       DECIMAL(15,2)  NOT NULL DEFAULT 0.00,
    status        VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE',  -- ACTIVE, FROZEN, CLOSED
    created_at    TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_account_customer
        FOREIGN KEY (customer_id) REFERENCES customer(customer_id)
        ON DELETE CASCADE,

    CONSTRAINT chk_account_type
        CHECK (account_type IN ('SAVINGS', 'CURRENT')),

    CONSTRAINT chk_account_status
        CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED')),

    CONSTRAINT chk_account_balance_nonnegative
        CHECK (balance >= 0)
);

-- ------------------------------------------------------------
-- TRANSACTION
-- Owned by Person 2. Columns match TransactionDAO exactly:
-- transaction_id, account_id, transaction_type, amount,
-- description, transaction_date, status
-- + related_account_id: new column for transfers (null for
--   plain deposit/withdrawal, set on both legs of a transfer)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS transaction (
    transaction_id      INT AUTO_INCREMENT PRIMARY KEY,
    account_id           INT NOT NULL,
    related_account_id   INT NULL,
    transaction_type     VARCHAR(20)    NOT NULL,  -- DEPOSIT, WITHDRAWAL, TRANSFER_OUT, TRANSFER_IN
    amount                DECIMAL(15,2)  NOT NULL,
    description           VARCHAR(255),
    transaction_date      TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status                VARCHAR(20)    NOT NULL DEFAULT 'SUCCESS',  -- SUCCESS, FAILED

    CONSTRAINT fk_transaction_account
        FOREIGN KEY (account_id) REFERENCES account(account_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_transaction_related_account
        FOREIGN KEY (related_account_id) REFERENCES account(account_id)
        ON DELETE SET NULL,

    CONSTRAINT chk_transaction_type
        CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER_OUT', 'TRANSFER_IN')),

    CONSTRAINT chk_transaction_status
        CHECK (status IN ('SUCCESS', 'FAILED')),

    CONSTRAINT chk_transaction_amount_positive
        CHECK (amount > 0)
);

-- ------------------------------------------------------------
-- LOAN
-- Owned by Person 2. Columns match the Loan model:
-- loan_id, customer_id, loan_type, amount, interest_rate,
-- status, application_date
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS loan (
    loan_id           INT AUTO_INCREMENT PRIMARY KEY,
    customer_id       INT NOT NULL,
    loan_type         VARCHAR(20)    NOT NULL,   -- PERSONAL, HOME, EDUCATION, VEHICLE, BUSINESS
    amount            DECIMAL(15,2)  NOT NULL,
    interest_rate     DECIMAL(5,2)   NOT NULL,
    status            VARCHAR(20)    NOT NULL DEFAULT 'PENDING',  -- PENDING, APPROVED, REJECTED
    application_date  TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_loan_customer
        FOREIGN KEY (customer_id) REFERENCES customer(customer_id)
        ON DELETE CASCADE,

    CONSTRAINT chk_loan_type
        CHECK (loan_type IN ('PERSONAL', 'HOME', 'EDUCATION', 'VEHICLE', 'BUSINESS')),

    CONSTRAINT chk_loan_status
        CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),

    CONSTRAINT chk_loan_amount_positive
        CHECK (amount > 0),

    CONSTRAINT chk_loan_interest_rate_reasonable
        CHECK (interest_rate >= 0 AND interest_rate <= 100)
);

-- ------------------------------------------------------------
-- Helpful indexes (not strictly required, but speed up the
-- lookups your DAOs already perform, and demonstrate index
-- awareness for your RDBMS section)
-- ------------------------------------------------------------
CREATE INDEX idx_account_customer_id ON account(customer_id);
CREATE INDEX idx_transaction_account_id ON transaction(account_id);
CREATE INDEX idx_transaction_related_account_id ON transaction(related_account_id);
CREATE INDEX idx_loan_customer_id ON loan(customer_id);

-- ------------------------------------------------------------
-- VIEW: account_summary
-- Lives here, not just in reports.sql, because ReportDAO in the
-- live Java app queries this view directly (admin Reports menu,
-- option 3). It must exist after every fresh schema load, not
-- only when reports.sql happens to be run manually for a demo.
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW account_summary AS
SELECT
    a.account_id,
    c.customer_id,
    c.name AS customer_name,
    a.account_type,
    a.balance,
    a.status
FROM account a
JOIN customer c ON a.customer_id = c.customer_id;

-- ------------------------------------------------------------
-- VIEW: account_summary
-- A reusable, pre-joined view of accounts with their owning
-- customer's name — used by the admin reporting feature
-- (ReportDAO.getActiveAccountSummary) instead of repeating the
-- JOIN by hand every time.
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW account_summary AS
SELECT a.account_id, c.customer_id, c.name AS customer_name,
       a.account_type, a.balance, a.status
FROM account a
JOIN customer c ON a.customer_id = c.customer_id;
