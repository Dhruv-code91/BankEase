package com.bankease.service;

import java.util.List;
import java.util.Map;

import com.bankease.dao.AccountDAO;
import com.bankease.dao.CustomerDAO;
import com.bankease.dao.LoanDAO;
import com.bankease.dao.ReportDAO;
import com.bankease.dao.TransactionDAO;
import com.bankease.exception.InvalidLoanStatusException;
import com.bankease.exception.LoanNotFoundException;
import com.bankease.model.Account;
import com.bankease.model.Customer;
import com.bankease.model.Loan;
import com.bankease.model.Transaction;

public class AdminService {

    // Simple hardcoded credentials for a single admin - no ADMIN table
    // exists in the schema, and one admin user doesn't justify one.
    // Change these, or move to an env var like BANKEASE_DB_PASSWORD
    // does, before this is ever used somewhere real.
    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private final CustomerDAO customerDAO;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final LoanDAO loanDAO;
    private final AccountService accountService;
    private final LoanService loanService;
    private final ReportDAO reportDAO;

    public AdminService() {
        this.customerDAO = new CustomerDAO();
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        this.loanDAO = new LoanDAO();
        this.accountService = new AccountService();
        this.loanService = new LoanService();
        this.reportDAO = new ReportDAO();
    }

    public boolean login(String username, String password) {
        return ADMIN_USERNAME.equals(username)
                && ADMIN_PASSWORD.equals(password);
    }

    public List<Customer> viewCustomers() {
        return customerDAO.getAllCustomers();
    }

    public List<Account> viewAccounts() {
        return accountDAO.getAllAccounts();
    }

    public List<Transaction> viewTransactions() {
        return transactionDAO.getAllTransactions();
    }

    public List<Loan> viewLoans() {
        return loanDAO.getAllLoans();
    }
    
    public List<Map<String, Object>> getAccountActivityReport() {
        return reportDAO.getAccountActivityReport();
    }

    public List<Map<String, Object>> getLoanStatusReport() {
        return reportDAO.getLoanStatusReport();
    }

    public List<Map<String, Object>> getAccountSummaryReport() {
        return reportDAO.getAccountSummary();
    }

    // Delegates to LoanService - AdminService doesn't reimplement
    // the pending-only check, it just reuses the rule that already exists.
    public boolean approveLoan(int loanId)
            throws LoanNotFoundException, InvalidLoanStatusException {
        return loanService.approveLoan(loanId);
    }

    public boolean rejectLoan(int loanId)
            throws LoanNotFoundException, InvalidLoanStatusException {
        return loanService.rejectLoan(loanId);
    }

    // Delegates to AccountService - same reasoning.
    public boolean freezeAccount(int accountId) {
        return accountService.freezeAccount(accountId);
    }

    public boolean unfreezeAccount(int accountId) {
        return accountService.unfreezeAccount(accountId);
    }
}