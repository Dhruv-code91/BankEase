package com.bankease.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.bankease.util.DBConnection;

public class ReportDAO {

    // Report 3 from reports.sql: transaction count + total per account
    public List<Map<String, Object>> getAccountActivityReport() {

        String sql = """
                SELECT a.account_id, c.name AS customer_name,
                       COUNT(t.transaction_id) AS transaction_count,
                       COALESCE(SUM(t.amount), 0) AS total_amount
                FROM account a
                JOIN customer c ON a.customer_id = c.customer_id
                LEFT JOIN transaction t ON t.account_id = a.account_id
                GROUP BY a.account_id, c.name
                ORDER BY transaction_count DESC
                """;

        return runQuery(sql);
    }

    // Report 7 from reports.sql: total loan amount by status
    public List<Map<String, Object>> getLoanStatusReport() {

        String sql = """
                SELECT status, COUNT(*) AS loan_count,
                       SUM(amount) AS total_amount
                FROM loan
                GROUP BY status
                """;

        return runQuery(sql);
    }

    // Report 11 from reports.sql: queries the account_summary VIEW
    // directly, exactly like a table
    public List<Map<String, Object>> getAccountSummary() {

        String sql = "SELECT * FROM account_summary WHERE status = 'ACTIVE'";

        return runQuery(sql);
    }

    // Shared by all three reports above: runs a query with no
    // parameters and converts each row into a Map of column name
    // to value, since these reports don't map to any one model class.
    private List<Map<String, Object>> runQuery(String sql) {

        List<Map<String, Object>> rows = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            int columnCount = resultSet.getMetaData().getColumnCount();

            while (resultSet.next()) {

                Map<String, Object> row = new LinkedHashMap<>();

                for (int i = 1; i <= columnCount; i++) {
                    String columnName = resultSet.getMetaData().getColumnLabel(i);
                    row.put(columnName, resultSet.getObject(i));
                }

                rows.add(row);
            }

        } catch (SQLException e) {
            System.out.println("Error generating report: " + e.getMessage());
        }

        return rows;
    }
}