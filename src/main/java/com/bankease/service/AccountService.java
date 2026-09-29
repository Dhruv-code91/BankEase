package com.bankease.service;

import java.math.BigDecimal;
import java.util.List;

import com.bankease.dao.AccountDAO;
import com.bankease.dao.CustomerDAO;
import com.bankease.model.Account;
import com.bankease.model.CurrentAccount;
import com.bankease.model.Customer;
import com.bankease.model.SavingsAccount;

public class AccountService {

    private final AccountDAO accountDAO;
    private final CustomerDAO customerDAO;

    public AccountService() {
        this.accountDAO = new AccountDAO();
        this.customerDAO = new CustomerDAO();
    }

    public boolean createAccount(int customerId,
                                 String accountType,
                                 BigDecimal initialBalance) {

        Customer customer =
                customerDAO.getCustomerById(customerId);

        if (customer == null) {
            System.out.println("Customer not found.");
            return false;
        }

        if (accountType == null || accountType.trim().isEmpty()) {
            System.out.println("Account type is required.");
            return false;
        }

        String normalizedType =
                accountType.trim().toUpperCase();

        if (!normalizedType.equals("SAVINGS")
                && !normalizedType.equals("CURRENT")) {

            System.out.println(
                    "Invalid account type. Use SAVINGS or CURRENT."
            );

            return false;
        }

        if (initialBalance == null) {
            System.out.println("Initial balance is required.");
            return false;
        }

        if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println(
                    "Initial balance cannot be negative."
            );

            return false;
        }

        Account account;

        if (normalizedType.equals("SAVINGS")) {
            account = new SavingsAccount(
                    customerId,
                    initialBalance
            );
        } else {
            account = new CurrentAccount(
                    customerId,
                    initialBalance
            );
        }

        return accountDAO.createAccount(account);
    }

    public Account getAccount(int accountId) {

        return accountDAO.getAccountById(accountId);
    }

    public List<Account> getCustomerAccounts(int customerId) {

        Customer customer =
                customerDAO.getCustomerById(customerId);

        if (customer == null) {
            System.out.println("Customer not found.");
            return List.of();
        }

        return accountDAO.getAccountsByCustomerId(customerId);
    }

    public boolean customerOwnsAccount(int customerId,
                                       int accountId) {

        Account account =
                accountDAO.getAccountById(accountId);

        if (account == null) {
            return false;
        }

        return account.getCustomerId() == customerId;
    }

        public boolean freezeAccount(int accountId) {

        Account account = accountDAO.getAccountById(accountId);

        if (account == null) {
            System.out.println("Account not found.");
            return false;
        }

        if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
            System.out.println(
                    "Only an ACTIVE account can be frozen. Current status: "
                    + account.getStatus());
            return false;
        }

        return accountDAO.updateStatus(accountId, "FROZEN");
    }

    public boolean unfreezeAccount(int accountId) {

        Account account = accountDAO.getAccountById(accountId);

        if (account == null) {
            System.out.println("Account not found.");
            return false;
        }

        if (!"FROZEN".equalsIgnoreCase(account.getStatus())) {
            System.out.println(
                    "Only a FROZEN account can be unfrozen. Current status: "
                    + account.getStatus());
            return false;
        }

        return accountDAO.updateStatus(accountId, "ACTIVE");
    }
}