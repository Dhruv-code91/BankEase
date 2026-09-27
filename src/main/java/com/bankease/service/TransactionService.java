package com.bankease.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.bankease.dao.AccountDAO;
import com.bankease.dao.TransactionDAO;
import com.bankease.model.Account;
import com.bankease.model.Transaction;
import com.bankease.util.DBConnection;

public class TransactionService {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public TransactionService() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    public boolean transfer(int senderAccountId,
                            int receiverAccountId,
                            BigDecimal amount,
                            String description) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Transfer amount must be greater than zero.");
            return false;
        }

        if (senderAccountId == receiverAccountId) {
            System.out.println("Cannot transfer to the same account.");
            return false;
        }

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            Account sender =
                    accountDAO.getAccountById(connection, senderAccountId);

            Account receiver =
                    accountDAO.getAccountById(connection, receiverAccountId);

            if (sender == null) {
                System.out.println("Sender account not found.");
                connection.rollback();
                return false;
            }

            if (receiver == null) {
                System.out.println("Receiver account not found.");
                connection.rollback();
                return false;
            }

            if (!"ACTIVE".equalsIgnoreCase(sender.getStatus())) {
                System.out.println("Sender account is not active.");
                connection.rollback();
                return false;
            }

            if (!"ACTIVE".equalsIgnoreCase(receiver.getStatus())) {
                System.out.println("Receiver account is not active.");
                connection.rollback();
                return false;
            }

            if (sender.getBalance().compareTo(amount) < 0) {
                System.out.println("Insufficient balance for transfer.");
                connection.rollback();
                return false;
            }

            BigDecimal newSenderBalance =
                    sender.getBalance().subtract(amount);

            BigDecimal newReceiverBalance =
                    receiver.getBalance().add(amount);

            boolean senderUpdated = accountDAO.updateBalance(
                    connection, senderAccountId, newSenderBalance);

            boolean receiverUpdated = accountDAO.updateBalance(
                    connection, receiverAccountId, newReceiverBalance);

            if (!senderUpdated || !receiverUpdated) {
                connection.rollback();
                return false;
            }

            Transaction debit = new Transaction(
                    senderAccountId,
                    receiverAccountId,
                    "TRANSFER_OUT",
                    amount,
                    description
            );

            Transaction credit = new Transaction(
                    receiverAccountId,
                    senderAccountId,
                    "TRANSFER_IN",
                    amount,
                    description
            );

            boolean debitLogged =
                    transactionDAO.addTransaction(connection, debit);

            boolean creditLogged =
                    transactionDAO.addTransaction(connection, credit);

            if (!debitLogged || !creditLogged) {
                connection.rollback();
                return false;
            }

            connection.commit();

            return true;

        } catch (SQLException e) {
            System.out.println("Transfer failed: " + e.getMessage());
            return false;
        }
    }

    public List<Transaction> getTransactionHistory(int accountId) {

        Account account = accountDAO.getAccountById(accountId);

        if (account == null) {
            System.out.println("Account not found.");
            return List.of();
        }

        return transactionDAO.getTransactionsByAccountId(accountId);
    }
}