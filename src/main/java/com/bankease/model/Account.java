package com.bankease.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public abstract class Account {

    private int accountId;
    private int customerId;
    private BigDecimal balance;
    private String status;
    private LocalDateTime createdAt;

    // Default constructor
    public Account() {
    }

    // Constructor
    public Account(int customerId, BigDecimal balance) {
        this.customerId = customerId;
        this.balance = balance;
        this.status = "ACTIVE";
    }

    // Getters and Setters

    public int getAccountId() {
        return accountId;
    }

    public void setAccountId(int accountId) {
        this.accountId = accountId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Every account type must provide its own account type
    public abstract String getAccountType();

    @Override
    public String toString() {
        return "Account{" +
                "accountId=" + accountId +
                ", customerId=" + customerId +
                ", accountType='" + getAccountType() + '\'' +
                ", balance=" + balance +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}