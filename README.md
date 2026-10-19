# BankEase

A banking management system built with Java, JDBC and MySQL. Customers register, open accounts, move money and apply for loans; an admin approves loans, freezes accounts and runs reports. The database enforces the rules (keys, constraints, transactions), and the Java code is layered so SQL, business rules and menus stay separate.

**Status:** the console application is complete and tested. A web front end is in progress on a separate branch, and this README will be updated when it lands.

## Features

**Customer**
- Register and log in (passwords stored as BCrypt hashes)
- Open savings or current accounts, view accounts, balance enquiry
- Deposit, withdraw, and transfer money between accounts
- View transaction history
- Apply for a loan and track its status

**Admin**
- View all customers, accounts, transactions and loans
- Approve or reject loans
- Freeze or unfreeze accounts
- Reports: account activity, loan status summary, active account summary

## Tech stack

| Component | Choice |
| --- | --- |
| Language | Java 21 |
| Build | Maven |
| Database | MySQL 8.0.16 or newer (tested on 9.7) |
| Database access | JDBC, `mysql-connector-j` 9.4.0 |
| Password hashing | jBCrypt |

MySQL 8.0.16 is the minimum because earlier versions parse `CHECK` constraints but do not enforce them.

## Architecture

```mermaid
flowchart TD
    Main["Main: console menus"] --> Service["Service layer: validation and business rules"]
    Service --> DAO["DAO layer: all SQL, PreparedStatement only"]
    DAO --> JDBC["JDBC: DBConnection"]
    JDBC --> MySQL[("MySQL: bankease")]
```

Each layer calls only the one below it. `Main` contains no SQL, and the DAOs contain no business rules.

```
BankEase/
├── pom.xml
├── sql/
│   ├── 00_create_app_user.sql   one-time: creates the bankease_app user
│   ├── bankease.sql             schema: tables, indexes, account_summary view
│   ├── sample_data.sql          optional test data
│   └── reports.sql              optional: 11 demonstration queries
└── src/main/java/com/bankease/
    ├── Main.java
    ├── model/       Customer, Account (abstract), SavingsAccount, CurrentAccount, Transaction, Loan
    ├── dao/         CustomerDAO, AccountDAO, TransactionDAO, LoanDAO, ReportDAO
    ├── service/     CustomerService, AccountService, BankingService,
    │                TransactionService, LoanService, AdminService
    ├── exception/   LoanNotFoundException, InvalidLoanStatusException
    └── util/        DBConnection
```

## Getting started

### Prerequisites

- JDK 21 or newer
- Maven 3.8 or newer
- MySQL 8.0.16 or newer, running locally on port 3306
- Git

### 1. Clone

```bash
git clone https://github.com/Dhruv-code91/BankEase.git
cd BankEase
```

### 2. Create the application database user (once)

The app never connects as `root`. This script creates `bankease_app`, limited to the `bankease` schema. Run it with a MySQL account that has admin rights:

```bash
mysql -u root -p < sql/00_create_app_user.sql
```

The script sets a development password. If you change it, use the same value in step 4. If MySQL rejects a password with error 1819, choose one with uppercase, lowercase, a digit and a special character.

### 3. Create the schema

```bash
mysql -u bankease_app -p < sql/bankease.sql
```

> **Warning:** this drops and recreates the `bankease` database every time it runs. Do not run it against data you want to keep.

Optional test data and demonstration queries:

```bash
mysql -u bankease_app -p < sql/sample_data.sql
mysql -u bankease_app -p bankease < sql/reports.sql
```

The customers in `sample_data.sql` exist for the SQL reports only and cannot log in. Register through the app to create a customer you can log in with.

### 4. Set the database password

The Java app reads the password from an environment variable, so it never appears in the source.

macOS / Linux:
```bash
export BANKEASE_DB_PASSWORD='the-password-from-step-2'
```

Windows PowerShell:
```powershell
$env:BANKEASE_DB_PASSWORD = 'the-password-from-step-2'
```

To keep it across sessions on macOS, add the `export` line to `~/.zshrc`.

### 5. Build and run

```bash
mvn clean compile
mvn org.codehaus.mojo:exec-maven-plugin:3.1.0:java -Dexec.mainClass="com.bankease.Main"
```

### Logins

- **Customer:** choose "Register as a new customer", then log in with that email and password.
- **Admin:** username `admin`, password `admin123`. These are hardcoded in `AdminService` for development and must be replaced before any real use.

## Database

```mermaid
erDiagram
    CUSTOMER ||--o{ ACCOUNT : owns
    CUSTOMER ||--o{ LOAN : "applies for"
    ACCOUNT ||--o{ TRANSACTION : records
    ACCOUNT |o--o{ TRANSACTION : "other side of a transfer"
```

| Table | Purpose |
| --- | --- |
| `customer` | Registered customers; `email` and `phone` are unique; passwords are BCrypt hashes |
| `account` | Savings or current accounts with a balance and a status (ACTIVE, FROZEN, CLOSED) |
| `transaction` | Ledger entries: DEPOSIT, WITHDRAWAL, TRANSFER_OUT, TRANSFER_IN |
| `loan` | Loan applications with type, amount, interest rate and status (PENDING, APPROVED, REJECTED) |
| `account_summary` (view) | Accounts joined with their owner, used by the admin report |

Design choices worth knowing:

- Money is `DECIMAL(15,2)`, never floating point.
- `CHECK` constraints reject negative balances, non-positive amounts, unknown types and statuses even if the Java validation is bypassed.
- A transfer writes two rows (a debit and a credit) linked by `related_account_id`, so each account's history is a simple query.
- A transfer, deposit or withdrawal runs in one JDBC transaction: balance update and history row are committed together or rolled back together.
- Every statement that takes user input uses a `PreparedStatement`.

## Testing

Testing so far is manual: 32 edge cases run through the live menus covering invalid input, frozen accounts, ownership checks, malformed input, an injection attempt and oversized fields. Two defects were found and fixed. There are no automated unit tests yet.

## Known limitations

- No row locking: balances are read and written back without `SELECT ... FOR UPDATE`, so simultaneous operations on one account could overwrite each other. The app assumes one session at a time.
- The admin credentials are hardcoded and there is no admin table.
- The CLOSED account status exists in the schema, but nothing sets it.
- Loans stop at approval: no repayment schedule, EMI calculation or disbursement.
- There is no audit trail of admin actions.

## Roadmap

- Web front end (in progress)
- Service methods that return results or throw exceptions instead of printing, so a front end can show the reason for a failure
- Admin table with hashed credentials
- Row locking for concurrent use
- Loan repayment schedules
- Automated tests

## Troubleshooting

| Message | Cause and fix |
| --- | --- |
| `BANKEASE_DB_PASSWORD environment variable is not set` | Set the variable in the same terminal you run Maven from (step 4) |
| `Access denied for user 'bankease_app'` | The variable does not match the password set in `00_create_app_user.sql` |
| `ERROR 1819 ... does not satisfy the current policy requirements` | Choose a stronger password for the app user |
| `Table 'bankease.account_summary' doesn't exist` | Reload the schema with `bankease.sql`; the view is created there |

## Contributors

- **Swapnil Kumar Dash**: transactions, transfers, loans, admin module, reports, SQL schema and documentation
- **Pradyumn Pratap Singh**: customer and account module (registration, login, accounts, deposits and withdrawals)

Built as a Java OOP and RDBMS course project.
