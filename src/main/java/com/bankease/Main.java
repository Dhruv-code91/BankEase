package com.bankease;

import java.util.Scanner;

import com.bankease.model.Customer;
import com.bankease.service.CustomerService;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final CustomerService customerService = new CustomerService();

    public static void main(String[] args) {

        boolean running = true;

        while (running) {
            System.out.println("\n========== BANKEASE ==========");
            System.out.println("1. Register as a new customer");
            System.out.println("2. Customer Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> registerCustomer();
                case "2" -> customerLogin();
                case "3" -> System.out.println("Admin menu coming in a later step.");
                case "4" -> running = false;
                default -> System.out.println("Invalid option. Try again.");
            }
        }

        System.out.println("Thank you for using BankEase.");
        scanner.close();
    }

    private static void registerCustomer() {

        System.out.println("\n--- New Customer Registration ---");

        System.out.print("Name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Phone: ");
        String phone = scanner.nextLine().trim();

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Address: ");
        String address = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        Customer customer = new Customer();
        customer.setName(name);
        customer.setPhone(phone);
        customer.setEmail(email);
        customer.setAddress(address);
        customer.setPassword(password);

        boolean success = customerService.registerCustomer(customer);

        if (success) {
            System.out.println("Registration successful. You can now log in.");
        } else {
            System.out.println("Registration failed. See message above.");
        }
    }

    private static void customerLogin() {

        System.out.println("\n--- Customer Login ---");

        System.out.print("Email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        Customer customer = customerService.login(email, password);

        if (customer == null) {
            System.out.println("Login failed. Check your email and password.");
            return;
        }

        System.out.println("Welcome, " + customer.getName() + "!");
        customerMenu(customer);
    }

    private static void customerMenu(Customer customer) {

        boolean loggedIn = true;

        while (loggedIn) {
            System.out.println("\n--- Customer Menu (" + customer.getName() + ") ---");
            System.out.println("1. Logout");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> loggedIn = false;
                default -> System.out.println("That feature is coming in a later step.");
            }
        }

        System.out.println("Logged out.");
    }
}