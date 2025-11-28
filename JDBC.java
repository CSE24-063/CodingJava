// src/main/java/com/banking/util/DatabaseConnection.java
package com.banking.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class JDBC {
    private static final String URL = "jdbc:h2:file:./data/bankdb;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";


    private static Connection connection;

    static {
        try {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            initializeDatabase();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void initializeDatabase() throws SQLException {
        String[] createTables = {
                // Customers table
                "CREATE TABLE IF NOT EXISTS customers (" +
                        "id VARCHAR(36) PRIMARY KEY, " +
                        "firstName VARCHAR(50) NOT NULL, " +
                        "lastName VARCHAR(50) NOT NULL, " +
                        "email VARCHAR(100) UNIQUE NOT NULL, " +
                        "phone VARCHAR(15), " +
                        "address VARCHAR(200), " +
                        "password VARCHAR(100) NOT NULL, " +
                        "isEmployed BOOLEAN DEFAULT FALSE, " +
                        "companyName VARCHAR(100), " +
                        "companyAddress VARCHAR(200), " +
                        "createdDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",

                // Accounts table
                "CREATE TABLE IF NOT EXISTS accounts (" +
                        "accountNumber VARCHAR(20) PRIMARY KEY, " +
                        "customerId VARCHAR(36) NOT NULL, " +
                        "accountType VARCHAR(20) NOT NULL, " +
                        "balance DECIMAL(15,2) DEFAULT 0.00, " +
                        "interestRate DECIMAL(5,4) DEFAULT 0.00, " +
                        "openingDate DATE DEFAULT CURRENT_DATE, " +
                        "branch VARCHAR(50), " +
                        "status VARCHAR(20) DEFAULT 'ACTIVE', " +
                        "FOREIGN KEY (customerId) REFERENCES customers(id))",

                // Transactions table
                "CREATE TABLE IF NOT EXISTS transactions (" +
                        "id VARCHAR(36) PRIMARY KEY, " +
                        "accountNumber VARCHAR(20) NOT NULL, " +
                        "type VARCHAR(20) NOT NULL, " +
                        "amount DECIMAL(15,2) NOT NULL, " +
                        "transactionDate TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "description VARCHAR(200), " +
                        "balanceAfter DECIMAL(15,2), " +
                        "FOREIGN KEY (accountNumber) REFERENCES accounts(accountNumber))"
        };

        try (Statement stmt = connection.createStatement()) {
            for (String sql : createTables) {
                stmt.execute(sql);
            }

            // Insert sample data
            insertSampleData(stmt);
        }
    }

    private static void insertSampleData(Statement stmt) throws SQLException {
        // Sample customers including admin
        String[] sampleData = {
                "INSERT INTO customers (id, firstName, lastName, email, phone, address, password, isEmployed, companyName, companyAddress) VALUES " +
                        "('admin1', 'System', 'Admin', 'admin@modernbank.com', '+267 71 000 000', 'Gaborone, Botswana', 'admin123', true, 'Modern Bank Ltd', 'Central Business District'), " +
                        "('cust1', 'Tshepo', 'Molapo', 'tshepo.molapo@email.com', '+267 71 123 456', 'Block 8, Gaborone', 'password123', true, 'Government of Botswana', 'Government Enclave'), " +
                        "('cust2', 'Amanda', 'Seboni', 'amanda.seboni@email.com', '+267 71 234 567', 'Mogoditshane', 'password123', false, NULL, NULL), " +
                        "('cust3', 'Kagiso', 'Mokgosi', 'kagiso.mokgosi@email.com', '+267 71 345 678', 'Francistown', 'password123', true, 'Supermarket Chain', 'Francistown Mall'), " +
                        "('cust4', 'Lerato', 'Phiri', 'lerato.phiri@email.com', '+267 71 456 789', 'Maun', 'password123', true, 'Tourism Board', 'Maun Office Park'), " +
                        "('cust5', 'Odirile', 'Van', 'odirile.van@email.com', '+267 71 567 890', 'Palapye', 'password123', true, 'Botswana Power Corp', 'Morupule Power Station'), " +
                        "('cust6', 'Boipelo', 'Ntshole', 'boipelo.ntshole@email.com', '+267 71 678 901', 'Serowe', 'password123', false, NULL, NULL), " +
                        "('cust7', 'Kabelo', 'Dintwa', 'kabelo.dintwa@email.com', '+267 71 789 012', 'Mahalapye', 'password123', true, 'Water Utilities', 'Mahalapye Office'), " +
                        "('cust8', 'Onthatile', 'Motsumi', 'onthatile.motsumi@email.com', '+267 71 890 123', 'Lobatse', 'password123', true, 'Meat Commission', 'Lobatse Complex'), " +
                        "('cust9', 'Goitsemang', 'Kwere', 'goitsemang.kwere@email.com', '+267 71 901 234', 'Jwaneng', 'password123', true, 'Debswana', 'Jwaneng Mine'), " +
                        "('cust10', 'Masego', 'Rantao', 'masego.rantao@email.com', '+267 72 012 345', 'Orapa', 'password123', true, 'Debswana', 'Orapa Mine')",

                // Sample accounts
                "INSERT INTO accounts (accountNumber, customerId, accountType, balance, interestRate, branch) VALUES " +
                        "('MB-SAV-001', 'cust1', 'SAVINGS', 12500.00, 0.0005, 'Gaborone Main'), " +
                        "('MB-INV-001', 'cust1', 'INVESTMENT', 25500.00, 0.05, 'Gaborone Main'), " +
                        "('MB-CHQ-001', 'cust1', 'CHEQUE', 18750.00, 0.00, 'Gaborone Main'), " +
                        "('MB-SAV-002', 'cust2', 'SAVINGS', 8500.00, 0.0005, 'Francistown'), " +
                        "('MB-INV-002', 'cust3', 'INVESTMENT', 15200.00, 0.05, 'Francistown'), " +
                        "('MB-SAV-003', 'cust4', 'SAVINGS', 9200.00, 0.0005, 'Maun'), " +
                        "('MB-CHQ-002', 'cust4', 'CHEQUE', 21300.00, 0.00, 'Maun'), " +
                        "('MB-INV-003', 'cust5', 'INVESTMENT', 18700.00, 0.05, 'Palapye'), " +
                        "('MB-SAV-004', 'cust6', 'SAVINGS', 6300.00, 0.0005, 'Serowe'), " +
                        "('MB-CHQ-003', 'cust7', 'CHEQUE', 12400.00, 0.00, 'Mahalapye'), " +
                        "('MB-INV-004', 'cust8', 'INVESTMENT', 28900.00, 0.05, 'Lobatse'), " +
                        "('MB-SAV-005', 'cust9', 'SAVINGS', 15700.00, 0.0005, 'Jwaneng'), " +
                        "('MB-CHQ-004', 'cust10', 'CHEQUE', 19800.00, 0.00, 'Orapa')",

                // Sample transactions
                "INSERT INTO transactions (id, accountNumber, type, amount, description, balanceAfter) VALUES " +
                        "('txn1', 'MB-SAV-001', 'DEPOSIT', 5000.00, 'Initial deposit', 5000.00), " +
                        "('txn2', 'MB-SAV-001', 'DEPOSIT', 7500.00, 'Salary deposit', 12500.00), " +
                        "('txn3', 'MB-INV-001', 'DEPOSIT', 25500.00, 'Investment fund', 25500.00), " +
                        "('txn4', 'MB-CHQ-001', 'DEPOSIT', 18750.00, 'Business account opening', 18750.00)"
        };

        for (String sql : sampleData) {
            try {
                stmt.execute(sql);
            } catch (SQLException e) {
                System.out.println("Sample data already exists: " + e.getMessage());
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}