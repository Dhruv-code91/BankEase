package com.bankease.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.mindrot.jbcrypt.BCrypt;

import com.bankease.model.Customer;
import com.bankease.util.DBConnection;

public class CustomerDAO {

    public boolean addCustomer(Customer customer) {

        String sql = """
                INSERT INTO customer
                (name, phone, email, address, password)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getName());
            statement.setString(2, customer.getPhone());
            statement.setString(3, customer.getEmail());
            statement.setString(4, customer.getAddress());

            // Hash the password before storing it
            String hashedPassword = BCrypt.hashpw(
                    customer.getPassword(),
                    BCrypt.gensalt()
            );

            statement.setString(5, hashedPassword);

            int rows = statement.executeUpdate();

            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error adding customer: " + e.getMessage());
            return false;
        }
    }

    public Customer getCustomerById(int customerId) {

        String sql = "SELECT * FROM customer WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {

                Customer customer = new Customer();

                customer.setCustomerId(
                        resultSet.getInt("customer_id"));

                customer.setName(
                        resultSet.getString("name"));

                customer.setPhone(
                        resultSet.getString("phone"));

                customer.setEmail(
                        resultSet.getString("email"));

                customer.setAddress(
                        resultSet.getString("address"));

                return customer;
            }

        } catch (SQLException e) {
            System.out.println("Error finding customer: " + e.getMessage());
        }

        return null;
    }

        public List<Customer> getAllCustomers() {

        String sql = "SELECT * FROM customer";

        List<Customer> customers = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                Customer customer = new Customer();

                customer.setCustomerId(
                        resultSet.getInt("customer_id"));

                customer.setName(
                        resultSet.getString("name"));

                customer.setPhone(
                        resultSet.getString("phone"));

                customer.setEmail(
                        resultSet.getString("email"));

                customer.setAddress(
                        resultSet.getString("address"));

                customers.add(customer);
            }

        } catch (SQLException e) {
            System.out.println("Error finding customers: " + e.getMessage());
        }

        return customers;
    }

    public Customer login(String email, String password) {

    String sql = "SELECT * FROM customer WHERE email = ?";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, email);

        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {

            String storedHash = resultSet.getString("password");

            if (BCrypt.checkpw(password, storedHash)) {

                Customer customer = new Customer();

                customer.setCustomerId(
                        resultSet.getInt("customer_id"));

                customer.setName(
                        resultSet.getString("name"));

                customer.setPhone(
                        resultSet.getString("phone"));

                customer.setEmail(
                        resultSet.getString("email"));

                customer.setAddress(
                        resultSet.getString("address"));

                return customer;
            }
        }

    } catch (SQLException e) {
        System.out.println("Login error: " + e.getMessage());
    }

    return null;
}

public Customer getCustomerByEmail(String email) {

    String sql = "SELECT * FROM customer WHERE email = ?";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, email);

        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {

            Customer customer = new Customer();

            customer.setCustomerId(
                    resultSet.getInt("customer_id"));

            customer.setName(
                    resultSet.getString("name"));

            customer.setPhone(
                    resultSet.getString("phone"));

            customer.setEmail(
                    resultSet.getString("email"));

            customer.setAddress(
                    resultSet.getString("address"));

            return customer;
        }

    } catch (SQLException e) {
        System.out.println(
                "Error finding customer by email: "
                + e.getMessage());
    }

    return null;
}

public Customer getCustomerByPhone(String phone) {

    String sql = "SELECT * FROM customer WHERE phone = ?";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, phone);

        ResultSet resultSet = statement.executeQuery();

        if (resultSet.next()) {

            Customer customer = new Customer();

            customer.setCustomerId(
                    resultSet.getInt("customer_id"));

            customer.setName(
                    resultSet.getString("name"));

            customer.setPhone(
                    resultSet.getString("phone"));

            customer.setEmail(
                    resultSet.getString("email"));

            customer.setAddress(
                    resultSet.getString("address"));

            return customer;
        }

    } catch (SQLException e) {
        System.out.println(
                "Error finding customer by phone: "
                + e.getMessage());
    }

    return null;
}
}