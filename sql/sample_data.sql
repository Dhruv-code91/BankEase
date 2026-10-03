-- ============================================================
-- Sample data for testing Phase 15 reports.
-- NOT part of the real schema — run this manually after
-- bankease.sql, only for trying out report queries.
-- Safe to re-run: clears and reloads every time.
-- ============================================================

USE bankease;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE transaction;
TRUNCATE TABLE loan;
TRUNCATE TABLE account;
TRUNCATE TABLE customer;
SET FOREIGN_KEY_CHECKS = 1;

-- Three customers
INSERT INTO customer (name, phone, email, address, password) VALUES
('Asha Rao', '9000000001', 'asha@test.com', 'Jaipur', 'dummyhash'),
('Vikram Shah', '9000000002', 'vikram@test.com', 'Mumbai', 'dummyhash'),
('Nina Verma', '9000000003', 'nina@test.com', 'Delhi', 'dummyhash');

-- Accounts: Asha has 2, Vikram has 1, Nina has 1
INSERT INTO account (customer_id, account_type, balance, status) VALUES
(1, 'SAVINGS', 50000.00, 'ACTIVE'),
(1, 'CURRENT', 15000.00, 'ACTIVE'),
(2, 'SAVINGS', 8000.00, 'ACTIVE'),
(3, 'SAVINGS', 2000.00, 'ACTIVE');

-- Transactions: account 1 is heavily used (6 transactions, so it
-- clears the HAVING COUNT(*) >= 5 threshold in reports.sql),
-- account 4 barely used (1 transaction)
INSERT INTO transaction (account_id, transaction_type, amount, description) VALUES
(1, 'DEPOSIT', 10000.00, 'Salary'),
(1, 'WITHDRAWAL', 2000.00, 'ATM'),
(1, 'DEPOSIT', 5000.00, 'Bonus'),
(1, 'WITHDRAWAL', 1000.00, 'Groceries'),
(1, 'DEPOSIT', 2500.00, 'Refund'),
(1, 'WITHDRAWAL', 500.00, 'Bill payment'),
(2, 'DEPOSIT', 3000.00, 'Transfer in'),
(3, 'DEPOSIT', 1000.00, 'Deposit'),
(4, 'DEPOSIT', 500.00, 'Opening deposit');

-- Loans: Asha and Vikram have loans, Nina has none
INSERT INTO loan (customer_id, loan_type, amount, interest_rate, status) VALUES
(1, 'HOME', 2000000.00, 8.50, 'APPROVED'),
(1, 'PERSONAL', 100000.00, 12.00, 'PENDING'),
(2, 'VEHICLE', 500000.00, 10.00, 'REJECTED'),
(2, 'EDUCATION', 300000.00, 9.00, 'APPROVED');
