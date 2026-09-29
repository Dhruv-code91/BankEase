package com.bankease.exception;

public class LoanNotFoundException extends Exception {

    public LoanNotFoundException(int loanId) {
        super("Loan not found with ID: " + loanId);
    }
}