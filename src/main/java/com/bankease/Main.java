package com.bankease;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

import com.bankease.model.Account;
import com.bankease.model.Customer;
import com.bankease.service.AccountService;
import com.bankease.service.BankingService;
import com.bankease.service.CustomerService;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final CustomerService customerService = new CustomerService(); 
    private static final AccountService accountService = new AccountService();
    private static final BankingService bankingService = new BankingService();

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
                case "3" -> System.out.println("Admin menu coming in a later step.");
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
            System.out.println("6. Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> createAccount(customer);
                case "2" -> viewAccounts(customer);
                case "3" -> balanceEnquiry(customer);
                case "4" -> deposit(customer);
                case "5" -> withdraw(customer);
                case "6" -> loggedIn = false;
                default -> System.out.println("Invalid option. Try again.");
            }
        }

        System.out.println("Logged out.");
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