package com.bankease.model;

import java.math.BigDecimal;

public class CurrentAccount extends Account {

    public CurrentAccount() {
        super();
    }

    public CurrentAccount(int customerId, BigDecimal balance) {
        super(customerId, balance);
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }
}