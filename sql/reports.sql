-- ============================================================
-- BankEase — Reporting / RDBMS Demonstration Queries
-- ============================================================
-- These are standalone queries to run and show during your
-- presentation/viva. They demonstrate JOINs, GROUP BY, HAVING,
-- aggregate functions, subqueries, and a VIEW, as required.
--
-- Run against the bankease database (sql/bankease.sql must
-- already be applied). None of these modify data.
-- ============================================================

USE bankease;

-- ------------------------------------------------------------
-- 1. Total transaction amount per account
--    Demonstrates: GROUP BY, SUM() aggregate, ORDER BY
-- ------------------------------------------------------------
SELECT account_id, SUM(amount) AS total_transaction_amount
FROM transaction
GROUP BY account_id
ORDER BY total_transaction_amount DESC;

-- ------------------------------------------------------------
-- 2. Transaction count per account
--    Demonstrates: GROUP BY, COUNT() aggregate
-- ------------------------------------------------------------
SELECT account_id, COUNT(*) AS transaction_count
FROM transaction
GROUP BY account_id
ORDER BY transaction_count DESC;

-- ------------------------------------------------------------
-- 3. Accounts with high transaction volume (5 or more transactions)
--    Demonstrates: GROUP BY + HAVING (filtering on an aggregate,
--    which WHERE cannot do, since WHERE runs before grouping)
-- ------------------------------------------------------------
SELECT account_id, COUNT(*) AS transaction_count, SUM(amount) AS total_amount
FROM transaction
GROUP BY account_id
HAVING COUNT(*) >= 5
ORDER BY total_amount DESC;

-- ------------------------------------------------------------
-- 4. Customers who have at least one loan (JOIN version)
--    Demonstrates: INNER JOIN, DISTINCT
-- ------------------------------------------------------------
SELECT DISTINCT c.customer_id, c.name, c.email
FROM customer c
JOIN loan l ON c.customer_id = l.customer_id;

-- ------------------------------------------------------------
-- 5. Same result, written as a subquery instead
--    Demonstrates: subquery with IN, as an alternative to a JOIN
-- ------------------------------------------------------------
SELECT customer_id, name, email
FROM customer
WHERE customer_id IN (SELECT customer_id FROM loan);

-- ------------------------------------------------------------
-- 6. All approved loans
--    Demonstrates: simple WHERE filter
-- ------------------------------------------------------------
SELECT loan_id, customer_id, loan_type, amount, interest_rate, status
FROM loan
WHERE status = 'APPROVED';

-- ------------------------------------------------------------
-- 7. Total loan amount, broken down by status
--    Demonstrates: GROUP BY with two aggregates at once
-- ------------------------------------------------------------
SELECT status, COUNT(*) AS loan_count, SUM(amount) AS total_amount
FROM loan
GROUP BY status;

-- ------------------------------------------------------------
-- 8. Full picture: customer + account + transaction (3-table JOIN)
--    Demonstrates: chained JOINs across three tables
-- ------------------------------------------------------------
SELECT c.name, a.account_id, a.account_type,
       t.transaction_type, t.amount, t.transaction_date
FROM customer c
JOIN account a ON c.customer_id = a.customer_id
JOIN transaction t ON a.account_id = t.account_id
ORDER BY t.transaction_date DESC;

-- ------------------------------------------------------------
-- 9. Customer + loan details together
--    Demonstrates: JOIN, ORDER BY
-- ------------------------------------------------------------
SELECT c.name, c.email, l.loan_type, l.amount, l.status
FROM customer c
JOIN loan l ON c.customer_id = l.customer_id
ORDER BY l.application_date DESC;

-- ------------------------------------------------------------
-- 10. Accounts with an above-average balance
--     Demonstrates: a subquery used inside a WHERE comparison
-- ------------------------------------------------------------
SELECT a.account_id, c.name, a.balance
FROM account a
JOIN customer c ON a.customer_id = c.customer_id
WHERE a.balance > (SELECT AVG(balance) FROM account);

-- ------------------------------------------------------------
-- 11. VIEW: a reusable, pre-joined summary of active accounts
--     Demonstrates: CREATE VIEW. A view doesn't store data itself —
--     it's a saved query that can be queried like a table, so
--     reports never have to repeat this JOIN by hand again.
-- ------------------------------------------------------------
CREATE OR REPLACE VIEW account_summary AS
SELECT a.account_id, c.customer_id, c.name AS customer_name,
       a.account_type, a.balance, a.status
FROM account a
JOIN customer c ON a.customer_id = c.customer_id;

-- Using the view:
SELECT * FROM account_summary WHERE status = 'ACTIVE';
