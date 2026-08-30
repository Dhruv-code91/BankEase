package com.bankease.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.bankease.model.Account;
import com.bankease.util.DBConnection;

public class AccountDAO {

    public boolean createAccount(Account account) {

        String sql = """
                INSERT INTO account
                (customer_id, account_type, balance, status)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, account.getCustomerId());
            statement.setString(2, account.getAccountType());
            statement.setBigDecimal(3, account.getBalance());
            statement.setString(4, account.getStatus());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error creating account: " + e.getMessage());
            return false;
        }
    }

    public Account getAccountById(int accountId) {

        String sql = "SELECT * FROM account WHERE account_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {

                Account account = new Account();

                account.setAccountId(
                        resultSet.getInt("account_id"));

                account.setCustomerId(
                        resultSet.getInt("customer_id"));

                account.setAccountType(
                        resultSet.getString("account_type"));

                account.setBalance(
                        resultSet.getBigDecimal("balance"));

                account.setStatus(
                        resultSet.getString("status"));

                if (resultSet.getTimestamp("created_at") != null) {
                    account.setCreatedAt(
                            resultSet.getTimestamp("created_at")
                                    .toLocalDateTime());
                }

                return account;
            }

        } catch (SQLException e) {
            System.out.println("Error finding account: " + e.getMessage());
        }

        return null;
    }

    public boolean updateBalance(int accountId, BigDecimal newBalance) {

        String sql = """
                UPDATE account
                SET balance = ?
                WHERE account_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, newBalance);
            statement.setInt(2, accountId);

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error updating balance: " + e.getMessage());
            return false;
        }
    }

    public boolean updateBalance(Connection connection,
                                 int accountId,
                                 BigDecimal newBalance) {

        String sql = """
                UPDATE account
                SET balance = ?
                WHERE account_id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, newBalance);
            statement.setInt(2, accountId);

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error updating balance: " + e.getMessage());
            return false;
        }
    }

    public List<Account> getAccountsByCustomerId(int customerId) {

        String sql = """
                SELECT *
                FROM account
                WHERE customer_id = ?
                ORDER BY account_id
                """;

        List<Account> accounts = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {

                Account account = new Account();

                account.setAccountId(
                        resultSet.getInt("account_id"));

                account.setCustomerId(
                        resultSet.getInt("customer_id"));

                account.setAccountType(
                        resultSet.getString("account_type"));

                account.setBalance(
                        resultSet.getBigDecimal("balance"));

                account.setStatus(
                        resultSet.getString("status"));

                if (resultSet.getTimestamp("created_at") != null) {
                    account.setCreatedAt(
                            resultSet.getTimestamp("created_at")
                                    .toLocalDateTime());
                }

                accounts.add(account);
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error finding customer accounts: "
                            + e.getMessage());
        }

        return accounts;
    }

    public Account getAccountById(Connection connection, int accountId) {

    String sql = "SELECT * FROM account WHERE account_id = ?";

    try (PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, accountId);

        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {

            Account account = new Account();

            account.setAccountId(
                    resultSet.getInt("account_id"));

            account.setCustomerId(
                    resultSet.getInt("customer_id"));

            account.setAccountType(
                    resultSet.getString("account_type"));

            account.setBalance(
                    resultSet.getBigDecimal("balance"));

            account.setStatus(
                    resultSet.getString("status"));

            if (resultSet.getTimestamp("created_at") != null) {
                account.setCreatedAt(
                        resultSet.getTimestamp("created_at")
                                .toLocalDateTime());
            }

            return account;
        }

    } catch (SQLException e) {
        System.out.println(
                "Error finding account: " + e.getMessage());
    }

    return null;
}
}