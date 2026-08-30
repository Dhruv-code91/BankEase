package com.bankease.model;

import java.math.BigDecimal;

public class SavingsAccount extends Account {

    public SavingsAccount() {
        super();
    }

    public SavingsAccount(int customerId, BigDecimal balance) {
        super(customerId, balance);
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }
}