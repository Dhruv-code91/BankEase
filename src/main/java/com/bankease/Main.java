package com.bankease;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.bankease.exception.InvalidLoanStatusException;
import com.bankease.exception.LoanNotFoundException;
import com.bankease.model.Account;
import com.bankease.model.Customer;
import com.bankease.model.Loan;
import com.bankease.model.Transaction;
import com.bankease.service.AccountService;
import com.bankease.service.AdminService;
import com.bankease.service.BankingService;
import com.bankease.service.CustomerService;
import com.bankease.service.LoanService;
import com.bankease.service.TransactionService;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final CustomerService customerService = new CustomerService(); 
    private static final AccountService accountService = new AccountService();
    private static final BankingService bankingService = new BankingService();
    private static final TransactionService transactionService = new TransactionService();
    private static final LoanService loanService = new LoanService();
    private static final AdminService adminService = new AdminService();

    public static void main(String[] args) {

        boolean running = true;

        while (running) {
            System.out.println("\n========== BANKEASE ==========");
            System.out.println("1. Register as a new customer");
            System.out.println("2. Customer Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> registerCustomer();
                case "2" -> customerLogin();
                case "3" -> adminLogin();
                case "4" -> running = false;
                default -> System.out.println("Invalid option. Try again.");
            }
        }

        System.out.println("Thank you for using BankEase.");
        scanner.close();
    }

    private static void registerCustomer() {

        System.out.println("\n--- New Customer Registration ---");

        System.out.print("Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Address: ");
        String address = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        Customer customer = new Customer();
        customer.setName(name);
        customer.setPhone(phone);
        customer.setEmail(email);
        customer.setAddress(address);
        customer.setPassword(password);

        boolean success = customerService.registerCustomer(customer);

        if (success) {
            System.out.println("Registration successful. You can now log in.");
        } else {
            System.out.println("Registration failed. See message above.");
        }
    }

    private static void customerLogin() {

        System.out.println("\n--- Customer Login ---");

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        Customer customer = customerService.login(email, password);

        if (customer == null) {
            System.out.println("Login failed. Check your email and password.");
            return;
        }

        System.out.println("Welcome, " + customer.getName() + "!");
        customerMenu(customer);
    }

    private static void customerMenu(Customer customer) {

        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n--- Customer Menu (" + customer.getName() + ") ---");
            System.out.println("1. Create Account");
            System.out.println("2. View My Accounts");
            System.out.println("3. Balance Enquiry");
            System.out.println("4. Deposit");
            System.out.println("5. Withdraw");
            System.out.println("6. Transfer Money");
            System.out.println("7. Transaction History");
            System.out.println("8. Apply for Loan");
            System.out.println("9. View My Loans");
            System.out.println("10. Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> createAccount(customer);
                case "2" -> viewAccounts(customer);
                case "3" -> balanceEnquiry(customer);
                case "4" -> deposit(customer);
                case "5" -> withdraw(customer);
                case "6" -> transferMoney(customer);
                case "7" -> transactionHistory(customer);
                case "8" -> applyForLoan(customer);
                case "9" -> viewMyLoans(customer);
                case "10" -> loggedIn = false;
                default -> System.out.println("Invalid option. Try again.");
            }
        }

        System.out.println("Logged out.");
    }

        private static void adminLogin() {

        System.out.println("\n--- Admin Login ---");

        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        if (!adminService.login(username, password)) {
            System.out.println("Admin login failed.");
            return;
        }

        System.out.println("Welcome, Admin.");
        adminMenu();
    }

    private static void adminMenu() {

        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n--- Admin Menu ---");
            System.out.println("1. View Customers");
            System.out.println("2. View Accounts");
            System.out.println("3. View Transactions");
            System.out.println("4. View Loans");
            System.out.println("5. Approve Loan");
            System.out.println("6. Reject Loan");
            System.out.println("7. Freeze Account");
            System.out.println("8. Unfreeze Account");
            System.out.println("9. Reports");
            System.out.println("10. Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> viewAllCustomers();
                case "2" -> viewAllAccounts();
                case "3" -> viewAllTransactions();
                case "4" -> viewAllLoans();
                case "5" -> decideLoan(true);
                case "6" -> decideLoan(false);
                case "7" -> setAccountFrozen(true);
                case "8" -> setAccountFrozen(false);
                case "9" -> showReports();
                case "10" -> loggedIn = false;
                default -> System.out.println("Invalid option. Try again.");
            }
        }

        System.out.println("Admin logged out.");
    }

    private static void viewAllCustomers() {

        System.out.println("\n--- All Customers ---");

        for (Customer c : adminService.viewCustomers()) {
            System.out.println(
                    "ID: " + c.getCustomerId()
                    + " | Name: " + c.getName()
                    + " | Phone: " + c.getPhone()
                    + " | Email: " + c.getEmail());
        }
    }

    private static void viewAllAccounts() {

        System.out.println("\n--- All Accounts ---");

        for (Account a : adminService.viewAccounts()) {
            System.out.println(
                    "ID: " + a.getAccountId()
                    + " | Customer ID: " + a.getCustomerId()
                    + " | Type: " + a.getAccountType()
                    + " | Balance: " + a.getBalance()
                    + " | Status: " + a.getStatus());
        }
    }

    private static void viewAllTransactions() {

        System.out.println("\n--- All Transactions ---");

        for (Transaction t : adminService.viewTransactions()) {
            System.out.println(
                    "ID: " + t.getTransactionId()
                    + " | Account: " + t.getAccountId()
                    + " | Type: " + t.getTransactionType()
                    + " | Amount: " + t.getAmount()
                    + " | Date: " + t.getTransactionDate());
        }
    }

    private static void viewAllLoans() {

        System.out.println("\n--- All Loans ---");

        for (Loan l : adminService.viewLoans()) {
            System.out.println(
                    "ID: " + l.getLoanId()
                    + " | Customer: " + l.getCustomerId()
                    + " | Type: " + l.getLoanType()
                    + " | Amount: " + l.getAmount()
                    + " | Status: " + l.getStatus());
        }
    }

    // Shared by both menu options 5 and 6 - approve is just
    // "reject with the opposite outcome" from the menu's point of view.
    private static void decideLoan(boolean approve) {

        System.out.println(approve ? "\n--- Approve Loan ---" : "\n--- Reject Loan ---");

        System.out.print("Loan ID: ");
        String input = scanner.nextLine().trim();

        int loanId;

        try {
            loanId = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("That's not a valid loan ID.");
            return;
        }

        try {
            boolean success = approve
                    ? adminService.approveLoan(loanId)
                    : adminService.rejectLoan(loanId);

            System.out.println(success
                    ? "Loan " + (approve ? "approved." : "rejected.")
                    : "Operation failed.");

        } catch (LoanNotFoundException | InvalidLoanStatusException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void setAccountFrozen(boolean freeze) {

        System.out.println(freeze ? "\n--- Freeze Account ---" : "\n--- Unfreeze Account ---");

        System.out.print("Account ID: ");
        String input = scanner.nextLine().trim();

        int accountId;

        try {
            accountId = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("That's not a valid account ID.");
            return;
        }

        boolean success = freeze
                ? adminService.freezeAccount(accountId)
                : adminService.unfreezeAccount(accountId);

        System.out.println(success
                ? "Account " + (freeze ? "frozen." : "unfrozen.")
                : "Operation failed. See message above.");
    }

    private static void showReports() {

        System.out.println("\n--- Reports ---");
        System.out.println("1. Account Activity");
        System.out.println("2. Loan Status Summary");
        System.out.println("3. Active Account Summary");
        System.out.print("Choose a report: ");

        String choice = scanner.nextLine().trim();

        List<Map<String, Object>> rows = switch (choice) {
            case "1" -> adminService.getAccountActivityReport();
            case "2" -> adminService.getLoanStatusReport();
            case "3" -> adminService.getAccountSummaryReport();
            default -> null;
        };

        if (rows == null) {
            System.out.println("Invalid option.");
            return;
        }

        if (rows.isEmpty()) {
            System.out.println("No data available.");
            return;
        }

        for (Map<String, Object> row : rows) {
            System.out.println(row);
        }
    }

    private static void createAccount(Customer customer) {

        System.out.println("\n--- Create Account ---");

        System.out.print("Account type (SAVINGS/CURRENT): ");
        String type = scanner.nextLine().trim();

        System.out.print("Initial deposit amount: ");
        BigDecimal amount = readAmount();

        if (amount == null) {
            return;
        }

        boolean success = accountService.createAccount(
                customer.getCustomerId(), type, amount);

        if (success) {
            System.out.println("Account created successfully.");
        } else {
            System.out.println("Account creation failed. See message above.");
        }
    }

    private static void viewAccounts(Customer customer) {

        System.out.println("\n--- My Accounts ---");

        List<Account> accounts =
                accountService.getCustomerAccounts(customer.getCustomerId());

        if (accounts.isEmpty()) {
            System.out.println("You have no accounts yet.");
            return;
        }

        for (Account account : accounts) {
            System.out.println(
                    "Account ID: " + account.getAccountId()
                    + " | Type: " + account.getAccountType()
                    + " | Balance: " + account.getBalance()
                    + " | Status: " + account.getStatus());
        }
    }

    private static void balanceEnquiry(Customer customer) {

        System.out.println("\n--- Balance Enquiry ---");

        int accountId = readAccountIdOwnedBy(customer);

        if (accountId == -1) {
            return;
        }

        Account account = accountService.getAccount(accountId);
        System.out.println("Balance: " + account.getBalance());
    }

    private static void deposit(Customer customer) {

        System.out.println("\n--- Deposit ---");

        int accountId = readAccountIdOwnedBy(customer);

        if (accountId == -1) {
            return;
        }

        System.out.print("Amount to deposit: ");
        BigDecimal amount = readAmount();

        if (amount == null) {
            return;
        }

        boolean success = bankingService.deposit(accountId, amount, "Cash deposit");

        if (success) {
            System.out.println("Deposit successful.");
        } else {
            System.out.println("Deposit failed. See message above.");
        }
    }

    private static void withdraw(Customer customer) {

        System.out.println("\n--- Withdraw ---");

        int accountId = readAccountIdOwnedBy(customer);

        if (accountId == -1) {
            return;
        }

        System.out.print("Amount to withdraw: ");
        BigDecimal amount = readAmount();

        if (amount == null) {
            return;
        }

        boolean success = bankingService.withdraw(accountId, amount, "Cash withdrawal");

        if (success) {
            System.out.println("Withdrawal successful.");
        } else {
            System.out.println("Withdrawal failed. See message above.");
        }
    }

        private static void transferMoney(Customer customer) {

        System.out.println("\n--- Transfer Money ---");

        int senderAccountId = readAccountIdOwnedBy(customer);

        if (senderAccountId == -1) {
            return;
        }

        System.out.print("Receiver Account ID: ");
        String receiverInput = scanner.nextLine().trim();

        int receiverAccountId;

        try {
            receiverAccountId = Integer.parseInt(receiverInput);
        } catch (NumberFormatException e) {
            System.out.println("That's not a valid account ID.");
            return;
        }

        System.out.print("Amount to transfer: ");
        BigDecimal amount = readAmount();

        if (amount == null) {
            return;
        }

        System.out.print("Description (optional): ");
        String description = scanner.nextLine().trim();

        boolean success = transactionService.transfer(
                senderAccountId, receiverAccountId, amount, description);

        if (success) {
            System.out.println("Transfer successful.");
        } else {
            System.out.println("Transfer failed. See message above.");
        }
    }

    private static void transactionHistory(Customer customer) {

        System.out.println("\n--- Transaction History ---");

        int accountId = readAccountIdOwnedBy(customer);

        if (accountId == -1) {
            return;
        }

        List<Transaction> history =
                transactionService.getTransactionHistory(accountId);

        if (history.isEmpty()) {
            System.out.println("No transactions found for this account.");
            return;
        }

        for (Transaction t : history) {
            System.out.println(
                    t.getTransactionType() + " | Amount: " + t.getAmount()
                    + " | Date: " + t.getTransactionDate()
                    + " | " + t.getDescription());
        }
    }

    private static void applyForLoan(Customer customer) {

        System.out.println("\n--- Apply for Loan ---");

        System.out.print("Loan type (PERSONAL/HOME/EDUCATION/VEHICLE/BUSINESS): ");
        String loanType = scanner.nextLine().trim();

        System.out.print("Loan amount: ");
        BigDecimal amount = readAmount();

        if (amount == null) {
            return;
        }

        try {
            boolean success = loanService.applyForLoan(
                    customer.getCustomerId(), loanType, amount);

            if (success) {
                System.out.println("Loan application submitted. Status: PENDING");
            } else {
                System.out.println("Loan application failed.");
            }

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void viewMyLoans(Customer customer) {

        System.out.println("\n--- My Loans ---");

        try {
            List<Loan> loans =
                    loanService.getLoansByCustomer(customer.getCustomerId());

            if (loans.isEmpty()) {
                System.out.println("You have no loans.");
                return;
            }

            for (Loan loan : loans) {
                System.out.println(
                        "Loan ID: " + loan.getLoanId()
                        + " | Type: " + loan.getLoanType()
                        + " | Amount: " + loan.getAmount()
                        + " | Rate: " + loan.getInterestRate() + "%"
                        + " | Status: " + loan.getStatus());
            }

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    // Shared by every operation that needs one specific account:
    // reads the ID, confirms it belongs to this customer, and
    // returns -1 (an impossible real account ID) as a "stop" signal
    // if either check fails.
    private static int readAccountIdOwnedBy(Customer customer) {

        System.out.print("Account ID: ");
        String input = scanner.nextLine().trim();

        int accountId;

        try {
            accountId = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("That's not a valid account ID.");
            return -1;
        }

        boolean owns = accountService.customerOwnsAccount(
                customer.getCustomerId(), accountId);

        if (!owns) {
            System.out.println("That account does not belong to you, or does not exist.");
            return -1;
        }

        return accountId;
    }

    // Shared amount-parsing used by deposit/withdraw/create account.
    private static BigDecimal readAmount() {

        String input = scanner.nextLine().trim();

        try {
            return new BigDecimal(input);
        } catch (NumberFormatException e) {
            System.out.println("That's not a valid amount.");
            return null;
        }
    }
}