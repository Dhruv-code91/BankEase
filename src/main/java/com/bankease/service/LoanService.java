package com.bankease.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.bankease.dao.CustomerDAO;
import com.bankease.dao.LoanDAO;
import com.bankease.exception.InvalidLoanStatusException;
import com.bankease.exception.LoanNotFoundException;
import com.bankease.model.Customer;
import com.bankease.model.Loan;

public class LoanService {

    // Annual interest rate (%) for each loan type.
    // The bank sets the rate, not the customer.
    private static final Map<String, BigDecimal> INTEREST_RATES = new HashMap<>();

    static {
        INTEREST_RATES.put("PERSONAL", new BigDecimal("12.00"));
        INTEREST_RATES.put("HOME", new BigDecimal("8.50"));
        INTEREST_RATES.put("EDUCATION", new BigDecimal("9.00"));
        INTEREST_RATES.put("VEHICLE", new BigDecimal("10.00"));
        INTEREST_RATES.put("BUSINESS", new BigDecimal("11.00"));
    }

    private final LoanDAO loanDAO;
    private final CustomerDAO customerDAO;

    public LoanService() {
        this.loanDAO = new LoanDAO();
        this.customerDAO = new CustomerDAO();
    }

    // Invalid input -> IllegalArgumentException (built-in, no custom class needed).
    // Returns true if the loan was saved.
    public boolean applyForLoan(int customerId, String loanType, BigDecimal amount) {

        Customer customer = customerDAO.getCustomerById(customerId);

        if (customer == null) {
            throw new IllegalArgumentException("Customer not found.");
        }

        if (loanType == null || !INTEREST_RATES.containsKey(loanType.toUpperCase())) {
            throw new IllegalArgumentException(
                    "Invalid loan type. Choose from: " + INTEREST_RATES.keySet());
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Loan amount must be greater than zero.");
        }

        String type = loanType.toUpperCase();
        Loan loan = new Loan(customerId, type, amount, INTEREST_RATES.get(type));

        return loanDAO.applyLoan(loan);
    }

    // Simple interest = principal x rate x years / 100
    public BigDecimal calculateInterest(BigDecimal principal,
                                        BigDecimal ratePercent,
                                        int years) {
        return principal
                .multiply(ratePercent)
                .multiply(BigDecimal.valueOf(years))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    // Overload: same calculation, taking the values from a Loan object
    public BigDecimal calculateInterest(Loan loan, int years) {
        return calculateInterest(loan.getAmount(), loan.getInterestRate(), years);
    }

    public boolean approveLoan(int loanId)
            throws LoanNotFoundException, InvalidLoanStatusException {
        return decideLoan(loanId, "APPROVED");
    }

    public boolean rejectLoan(int loanId)
            throws LoanNotFoundException, InvalidLoanStatusException {
        return decideLoan(loanId, "REJECTED");
    }

    // Only a PENDING loan can be approved or rejected.
    private boolean decideLoan(int loanId, String newStatus)
            throws LoanNotFoundException, InvalidLoanStatusException {

        Loan loan = getLoan(loanId);

        if (!"PENDING".equals(loan.getStatus())) {
            throw new InvalidLoanStatusException(
                    "Loan " + loanId + " is already " + loan.getStatus()
                    + " and cannot be changed to " + newStatus + ".");
        }

        return loanDAO.updateLoanStatus(loanId, newStatus);
    }

    public Loan getLoan(int loanId) throws LoanNotFoundException {

        Loan loan = loanDAO.getLoanById(loanId);

        if (loan == null) {
            throw new LoanNotFoundException(loanId);
        }

        return loan;
    }

    public String getLoanStatus(int loanId) throws LoanNotFoundException {
        return getLoan(loanId).getStatus();
    }

    public List<Loan> getLoansByCustomer(int customerId) {

        if (customerDAO.getCustomerById(customerId) == null) {
            throw new IllegalArgumentException("Customer not found.");
        }

        return loanDAO.getLoansByCustomer(customerId);
    }

    public List<Loan> getAllLoans() {
        return loanDAO.getAllLoans();
    }
}