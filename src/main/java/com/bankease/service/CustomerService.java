package com.bankease.service;

import com.bankease.dao.CustomerDAO;
import com.bankease.model.Customer;

public class CustomerService {

    private final CustomerDAO customerDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
    }

    public boolean registerCustomer(Customer customer) {

        if (customer == null) {
            System.out.println("Customer data cannot be null.");
            return false;
        }

        if (isBlank(customer.getName())) {
            System.out.println("Name is required.");
            return false;
        }

        if (isBlank(customer.getPhone())) {
            System.out.println("Phone number is required.");
            return false;
        }

        if (isBlank(customer.getEmail())) {
            System.out.println("Email is required.");
            return false;
        }

        if (isBlank(customer.getPassword())) {
            System.out.println("Password is required.");
            return false;
        }

        if (customerDAO.getCustomerByEmail(customer.getEmail()) != null) {
            System.out.println("Email already registered.");
            return false;
        }

        if (customerDAO.getCustomerByPhone(customer.getPhone()) != null) {
            System.out.println("Phone number already registered.");
            return false;
        }

        return customerDAO.addCustomer(customer);
    }

    public Customer login(String email, String password) {

        if (isBlank(email) || isBlank(password)) {
            System.out.println("Email and password are required.");
            return null;
        }

        return customerDAO.login(email, password);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}