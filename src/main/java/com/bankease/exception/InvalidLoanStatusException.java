package com.bankease.exception;

public class InvalidLoanStatusException extends Exception {

    public InvalidLoanStatusException(String message) {
        super(message);
    }
}