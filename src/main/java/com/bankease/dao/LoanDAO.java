package com.bankease.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.bankease.model.Loan;
import com.bankease.util.DBConnection;

public class LoanDAO {

    public boolean applyLoan(Loan loan) {

        String sql = """
                INSERT INTO loan
                (customer_id, loan_type, amount, interest_rate, status)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, loan.getCustomerId());
            statement.setString(2, loan.getLoanType());
            statement.setBigDecimal(3, loan.getAmount());
            statement.setBigDecimal(4, loan.getInterestRate());
            statement.setString(5, loan.getStatus());

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error applying for loan: " + e.getMessage());
            return false;
        }
    }

    public Loan getLoanById(int loanId) {

        String sql = """
                SELECT *
                FROM loan
                WHERE loan_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, loanId);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return mapLoan(resultSet);
            }

        } catch (SQLException e) {
            System.out.println("Error finding loan: " + e.getMessage());
        }

        return null;
    }

    public List<Loan> getLoansByCustomer(int customerId) {

        String sql = """
                SELECT *
                FROM loan
                WHERE customer_id = ?
                ORDER BY application_date DESC
                """;

        List<Loan> loans = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                loans.add(mapLoan(resultSet));
            }

        } catch (SQLException e) {
            System.out.println("Error finding loans: " + e.getMessage());
        }

        return loans;
    }

    public List<Loan> getAllLoans() {

        String sql = """
                SELECT *
                FROM loan
                ORDER BY application_date DESC
                """;

        List<Loan> loans = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                loans.add(mapLoan(resultSet));
            }

        } catch (SQLException e) {
            System.out.println("Error finding all loans: " + e.getMessage());
        }

        return loans;
    }

    public boolean updateLoanStatus(int loanId, String status) {

        String sql = """
                UPDATE loan
                SET status = ?
                WHERE loan_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, loanId);

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error updating loan status: " + e.getMessage());
            return false;
        }
    }

    private Loan mapLoan(ResultSet resultSet) throws SQLException {

        Loan loan = new Loan();

        loan.setLoanId(resultSet.getInt("loan_id"));
        loan.setCustomerId(resultSet.getInt("customer_id"));
        loan.setLoanType(resultSet.getString("loan_type"));
        loan.setAmount(resultSet.getBigDecimal("amount"));
        loan.setInterestRate(resultSet.getBigDecimal("interest_rate"));
        loan.setStatus(resultSet.getString("status"));

        if (resultSet.getTimestamp("application_date") != null) {
            loan.setApplicationDate(
                    resultSet.getTimestamp("application_date").toLocalDateTime());
        }

        return loan;
    }
}