package com.bankease.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Loan {

    private int loanId;
    private int customerId;
    private String loanType;       // e.g. PERSONAL, HOME, EDUCATION
    private BigDecimal amount;
    private BigDecimal interestRate;
    private String status;         // PENDING, APPROVED, REJECTED
    private LocalDateTime applicationDate;

    public Loan() {
    }

    public Loan(int customerId, String loanType,
               BigDecimal amount, BigDecimal interestRate) {
        this.customerId = customerId;
        this.loanType = loanType;
        this.amount = amount;
        this.interestRate = interestRate;
        this.status = "PENDING";
    }

    public int getLoanId() {
        return loanId;
    }

    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getLoanType() {
        return loanType;
    }

    public void setLoanType(String loanType) {
        this.loanType = loanType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDateTime applicationDate) {
        this.applicationDate = applicationDate;
    }

    @Override
    public String toString() {
        return "Loan{" +
                "loanId=" + loanId +
                ", customerId=" + customerId +
                ", loanType='" + loanType + '\'' +
                ", amount=" + amount +
                ", interestRate=" + interestRate +
                ", status='" + status + '\'' +
                ", applicationDate=" + applicationDate +
                '}';
    }
}