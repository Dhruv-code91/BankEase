package com.bankease.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.bankease.model.Transaction;
import com.bankease.util.DBConnection;

public class TransactionDAO {

    public boolean addTransaction(Transaction transaction) {

        String sql = """
                INSERT INTO transaction
                (account_id, transaction_type, amount, description, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, transaction.getAccountId());
            statement.setString(2, transaction.getTransactionType());
            statement.setBigDecimal(3, transaction.getAmount());
            statement.setString(4, transaction.getDescription());
            statement.setString(5, transaction.getStatus());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error adding transaction: " + e.getMessage());
            return false;
        }
    }

    public Transaction getTransactionById(int transactionId) {

        String sql = """
                SELECT *
                FROM transaction
                WHERE transaction_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, transactionId);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {

                Transaction transaction = new Transaction();

                transaction.setTransactionId(
                        resultSet.getInt("transaction_id"));

                transaction.setAccountId(
                        resultSet.getInt("account_id"));

                transaction.setTransactionType(
                        resultSet.getString("transaction_type"));

                transaction.setAmount(
                        resultSet.getBigDecimal("amount"));

                transaction.setDescription(
                        resultSet.getString("description"));

                if (resultSet.getTimestamp("transaction_date") != null) {
                    transaction.setTransactionDate(
                            resultSet.getTimestamp("transaction_date")
                                    .toLocalDateTime());
                }

                transaction.setStatus(
                        resultSet.getString("status"));

                return transaction;
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error finding transaction: " + e.getMessage());
        }

        return null;
    }

    public List<Transaction> getTransactionsByAccountId(int accountId) {

        String sql = """
                SELECT *
                FROM transaction
                WHERE account_id = ?
                ORDER BY transaction_date DESC
                """;

        List<Transaction> transactions = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {

                Transaction transaction = new Transaction();

                transaction.setTransactionId(
                        resultSet.getInt("transaction_id"));

                transaction.setAccountId(
                        resultSet.getInt("account_id"));

                transaction.setTransactionType(
                        resultSet.getString("transaction_type"));

                transaction.setAmount(
                        resultSet.getBigDecimal("amount"));

                transaction.setDescription(
                        resultSet.getString("description"));

                if (resultSet.getTimestamp("transaction_date") != null) {
                    transaction.setTransactionDate(
                            resultSet.getTimestamp("transaction_date")
                                    .toLocalDateTime());
                }

                transaction.setStatus(
                        resultSet.getString("status"));

                transactions.add(transaction);
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error finding transactions: " + e.getMessage());
        }

        return transactions;
    }

    public boolean addTransaction(Connection connection,
                              Transaction transaction) {

    String sql = """
            INSERT INTO transaction
            (account_id, transaction_type, amount, description, status)
            VALUES (?, ?, ?, ?, ?)
            """;

    try (PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setInt(1, transaction.getAccountId());
        statement.setString(2, transaction.getTransactionType());
        statement.setBigDecimal(3, transaction.getAmount());
        statement.setString(4, transaction.getDescription());
        statement.setString(5, transaction.getStatus());

        int rows = statement.executeUpdate();

        return rows > 0;

    } catch (SQLException e) {
        System.out.println(
                "Error adding transaction: " + e.getMessage());
        return false;
    }
}
}