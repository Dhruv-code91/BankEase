package com.bankease.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

import com.bankease.dao.AccountDAO;
import com.bankease.dao.TransactionDAO;
import com.bankease.model.Account;
import com.bankease.model.Transaction;
import com.bankease.util.DBConnection;

public class BankingService {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public BankingService() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    public boolean deposit(int accountId,
                           BigDecimal amount,
                           String description) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Deposit amount must be greater than zero.");
            return false;
        }

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            Account account = accountDAO.getAccountById(accountId);

            if (account == null) {
                System.out.println("Account not found.");
                connection.rollback();
                return false;
            }

            if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
                System.out.println("Account is not active.");
                connection.rollback();
                return false;
            }

            BigDecimal newBalance =
                    account.getBalance().add(amount);

            boolean balanceUpdated =
                    accountDAO.updateBalance(
                            connection,
                            accountId,
                            newBalance
                    );

            if (!balanceUpdated) {
                connection.rollback();
                return false;
            }

            Transaction transaction = new Transaction(
                    accountId,
                    "DEPOSIT",
                    amount,
                    description
            );

            boolean transactionAdded =
                    addTransaction(connection, transaction);

            if (!transactionAdded) {
                connection.rollback();
                return false;
            }

            connection.commit();

            return true;

        } catch (SQLException e) {
            System.out.println("Deposit failed: " + e.getMessage());
            return false;
        }
    }

    public boolean withdraw(int accountId,
                            BigDecimal amount,
                            String description) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            System.out.println("Withdrawal amount must be greater than zero.");
            return false;
        }

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            Account account = accountDAO.getAccountById(accountId);

            if (account == null) {
                System.out.println("Account not found.");
                connection.rollback();
                return false;
            }

            if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
                System.out.println("Account is not active.");
                connection.rollback();
                return false;
            }

            if (account.getBalance().compareTo(amount) < 0) {
                System.out.println("Insufficient balance.");
                connection.rollback();
                return false;
            }

            BigDecimal newBalance =
                    account.getBalance().subtract(amount);

            boolean balanceUpdated =
                    accountDAO.updateBalance(
                            connection,
                            accountId,
                            newBalance
                    );

            if (!balanceUpdated) {
                connection.rollback();
                return false;
            }

            Transaction transaction = new Transaction(
                    accountId,
                    "WITHDRAWAL",
                    amount,
                    description
            );

            boolean transactionAdded =
                    addTransaction(connection, transaction);

            if (!transactionAdded) {
                connection.rollback();
                return false;
            }

            connection.commit();

            return true;

        } catch (SQLException e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
            return false;
        }
    }

    private boolean addTransaction(Connection connection,
                                   Transaction transaction)
            throws SQLException {

        String sql = """
                INSERT INTO transaction
                (account_id, transaction_type, amount, description, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (var statement = connection.prepareStatement(sql)) {

            statement.setInt(1, transaction.getAccountId());
            statement.setString(2, transaction.getTransactionType());
            statement.setBigDecimal(3, transaction.getAmount());
            statement.setString(4, transaction.getDescription());
            statement.setString(5, transaction.getStatus());

            return statement.executeUpdate() > 0;
        }
    }
}