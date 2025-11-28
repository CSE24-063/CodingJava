// src/main/java/com/banking/dao/BankingDAO.java
package com.banking.dao;

import com.banking.model.*;
import com.banking.util.JDBC;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BankingDAO {

    // Customer CRUD operations
    public boolean addCustomer(Customer customer) {
        String sql = "INSERT INTO customers (id, firstName, lastName, email, phone, address, password, isEmployed, companyName, companyAddress) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customer.getId());
            pstmt.setString(2, customer.getFirstName());
            pstmt.setString(3, customer.getLastName());
            pstmt.setString(4, customer.getEmail());
            pstmt.setString(5, customer.getPhone());
            pstmt.setString(6, customer.getAddress());
            pstmt.setString(7, customer.getPassword());
            pstmt.setBoolean(8, customer.isEmployed());
            pstmt.setString(9, customer.getCompanyName());
            pstmt.setString(10, customer.getCompanyAddress());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Customer getCustomer(String email, String password) {
        String sql = "SELECT * FROM customers WHERE email = ? AND password = ?";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return createCustomerFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Customer getCustomerById(String customerId) {
        String sql = "SELECT * FROM customers WHERE id = ?";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return createCustomerFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Customer getCustomerByEmail(String email) {
        String sql = "SELECT * FROM customers WHERE email = ?";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return createCustomerFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY firstName, lastName";

        try (Connection conn = JDBC.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                customers.add(createCustomerFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customers;
    }

    public boolean updateCustomer(Customer customer) {
        String sql = "UPDATE customers SET firstName = ?, lastName = ?, email = ?, phone = ?, address = ?, isEmployed = ?, companyName = ?, companyAddress = ? WHERE id = ?";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customer.getFirstName());
            pstmt.setString(2, customer.getLastName());
            pstmt.setString(3, customer.getEmail());
            pstmt.setString(4, customer.getPhone());
            pstmt.setString(5, customer.getAddress());
            pstmt.setBoolean(6, customer.isEmployed());
            pstmt.setString(7, customer.getCompanyName());
            pstmt.setString(8, customer.getCompanyAddress());
            pstmt.setString(9, customer.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateCustomerPassword(String customerId, String newPassword) {
        String sql = "UPDATE customers SET password = ? WHERE id = ?";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, newPassword);
            pstmt.setString(2, customerId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteCustomer(String customerId) {
        Connection conn = null;
        try {
            conn = JDBC.getConnection();
            conn.setAutoCommit(false);

            // Delete transactions
            String deleteTransactionsSQL = "DELETE FROM transactions WHERE accountNumber IN (SELECT accountNumber FROM accounts WHERE customerId = ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteTransactionsSQL)) {
                pstmt.setString(1, customerId);
                pstmt.executeUpdate();
            }

            // Delete accounts
            String deleteAccountsSQL = "DELETE FROM accounts WHERE customerId = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteAccountsSQL)) {
                pstmt.setString(1, customerId);
                pstmt.executeUpdate();
            }

            // Delete customer
            String deleteCustomerSQL = "DELETE FROM customers WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteCustomerSQL)) {
                pstmt.setString(1, customerId);
                int result = pstmt.executeUpdate();
                conn.commit();
                return result > 0;
            }
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public List<Customer> searchCustomers(String searchTerm) {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers WHERE firstName LIKE ? OR lastName LIKE ? OR email LIKE ? OR phone LIKE ? ORDER BY firstName, lastName";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String likeTerm = "%" + searchTerm + "%";
            pstmt.setString(1, likeTerm);
            pstmt.setString(2, likeTerm);
            pstmt.setString(3, likeTerm);
            pstmt.setString(4, likeTerm);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                customers.add(createCustomerFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customers;
    }

    private Customer createCustomerFromResultSet(ResultSet rs) throws SQLException {
        Customer customer = new Customer(
                rs.getString("id"),
                rs.getString("firstName"),
                rs.getString("lastName"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getString("password")
        );
        customer.setEmployed(rs.getBoolean("isEmployed"));
        customer.setCompanyName(rs.getString("companyName"));
        customer.setCompanyAddress(rs.getString("companyAddress"));
        return customer;
    }

    // Account CRUD operations
    public boolean addAccount(Account account) {
        String sql = "INSERT INTO accounts (accountNumber, customerId, accountType, balance, interestRate, branch) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, account.getAccountNumber());
            pstmt.setString(2, account.getCustomerId());
            pstmt.setString(3, account.getAccountType());
            pstmt.setDouble(4, account.getBalance());
            pstmt.setDouble(5, account.getInterestRate());
            pstmt.setString(6, account.getBranch());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Account> getAccountsByCustomer(String customerId) {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE customerId = ? AND status = 'ACTIVE' ORDER BY accountType, openingDate";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Account account = createAccountFromResultSet(rs);
                if (account != null) {
                    accounts.add(account);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return accounts;
    }

    public Account getAccountByNumber(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE accountNumber = ? AND status = 'ACTIVE'";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return createAccountFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Account> getAllAccounts() {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE status = 'ACTIVE' ORDER BY accountNumber";

        try (Connection conn = JDBC.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Account account = createAccountFromResultSet(rs);
                if (account != null) {
                    accounts.add(account);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return accounts;
    }

    public boolean updateAccountBalance(String accountNumber, double newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE accountNumber = ?";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, newBalance);
            pstmt.setString(2, accountNumber);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateAccount(Account account) {
        String sql = "UPDATE accounts SET balance = ?, interestRate = ?, branch = ? WHERE accountNumber = ?";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, account.getBalance());
            pstmt.setDouble(2, account.getInterestRate());
            pstmt.setString(3, account.getBranch());
            pstmt.setString(4, account.getAccountNumber());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteAccount(String accountNumber) {
        String sql = "UPDATE accounts SET status = 'CLOSED' WHERE accountNumber = ?";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Transaction operations
    public boolean addTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (id, accountNumber, type, amount, description, balanceAfter) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, transaction.getId());
            pstmt.setString(2, transaction.getAccountNumber());
            pstmt.setString(3, transaction.getType());
            pstmt.setDouble(4, transaction.getAmount());
            pstmt.setString(5, transaction.getDescription());
            pstmt.setDouble(6, transaction.getBalanceAfter());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Transaction> getTransactionsByAccount(String accountNumber) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE accountNumber = ? ORDER BY transactionDate DESC LIMIT 50";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Transaction transaction = new Transaction(
                        rs.getString("id"),
                        rs.getString("accountNumber"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getString("description")
                );
                transaction.setBalanceAfter(rs.getDouble("balanceAfter"));
                transactions.add(transaction);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions ORDER BY transactionDate DESC LIMIT 100";

        try (Connection conn = JDBC.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Transaction transaction = new Transaction(
                        rs.getString("id"),
                        rs.getString("accountNumber"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getString("description")
                );
                transaction.setBalanceAfter(rs.getDouble("balanceAfter"));
                transactions.add(transaction);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return transactions;
    }

    public boolean deleteTransaction(String transactionId) {
        String sql = "DELETE FROM transactions WHERE id = ?";

        try (Connection conn = JDBC.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, transactionId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Account createAccountFromResultSet(ResultSet rs) throws SQLException {
        String accountType = rs.getString("accountType");
        String accountNumber = rs.getString("accountNumber");
        String customerId = rs.getString("customerId");
        double balance = rs.getDouble("balance");
        String branch = rs.getString("branch");

        switch (accountType) {
            case "SAVINGS":
                return new Savings(accountNumber, customerId, balance, branch);
            case "INVESTMENT":
                return new Investment(accountNumber, customerId, balance, branch);
            case "CHEQUE":
                return new Cheque(accountNumber, customerId, balance, branch);
            default:
                return null;
        }
    }

    public String generateAccountNumber(String accountType) {
        String prefix = "MB-";
        switch (accountType) {
            case "SAVINGS": prefix += "SAV"; break;
            case "INVESTMENT": prefix += "INV"; break;
            case "CHEQUE": prefix += "CHQ"; break;
        }
        return prefix + "-" + String.format("%03d", (int)(Math.random() * 1000));
    }

    // Statistics and Reports
    public double getTotalBankBalance() {
        String sql = "SELECT SUM(balance) as total FROM accounts WHERE status = 'ACTIVE'";

        try (Connection conn = JDBC.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public int getTotalCustomers() {
        String sql = "SELECT COUNT(*) as total FROM customers";

        try (Connection conn = JDBC.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getTotalAccounts() {
        String sql = "SELECT COUNT(*) as total FROM accounts WHERE status = 'ACTIVE'";

        try (Connection conn = JDBC.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}