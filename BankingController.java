// src/main/java/com/banking/controller/BankingController.java
package com.banking.controller;

import com.banking.dao.BankingDAO;
import com.banking.model.*;
import java.util.List;
import java.util.UUID;

public class BankingController {
    private BankingDAO bankingDAO;
    private Customer currentCustomer;
    private boolean isAdminMode = false;

    public BankingController() {
        this.bankingDAO = new BankingDAO();
    }

    // Authentication methods
    public boolean login(String email, String password) {
        Customer customer = bankingDAO.getCustomer(email, password);
        if (customer != null) {
            this.currentCustomer = customer;
            this.isAdminMode = email.equals("admin@modernbank.com") && password.equals("admin123");
            return true;
        }
        return false;
    }

    public void logout() {
        this.currentCustomer = null;
        this.isAdminMode = false;
    }

    public Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public boolean isAdminMode() {
        return isAdminMode;
    }

    // Customer management - CRUD operations
    public boolean registerCustomer(String firstName, String lastName, String email,
                                    String phone, String address, String password,
                                    boolean isEmployed, String companyName, String companyAddress) {
        // Check if email already exists
        if (bankingDAO.getCustomerByEmail(email) != null) {
            throw new IllegalArgumentException("Email already exists. Please use a different email.");
        }

        String customerId = "cust-" + UUID.randomUUID().toString().substring(0, 8);
        Customer customer = new Customer(customerId, firstName, lastName, email, phone, address, password);
        customer.setEmployed(isEmployed);
        customer.setCompanyName(companyName);
        customer.setCompanyAddress(companyAddress);

        return bankingDAO.addCustomer(customer);
    }

    public boolean updateCustomerProfile(Customer updatedCustomer) {
        if (currentCustomer != null) {
            // Update current customer object
            currentCustomer.setFirstName(updatedCustomer.getFirstName());
            currentCustomer.setLastName(updatedCustomer.getLastName());
            currentCustomer.setEmail(updatedCustomer.getEmail());
            currentCustomer.setPhone(updatedCustomer.getPhone());
            currentCustomer.setAddress(updatedCustomer.getAddress());
            currentCustomer.setEmployed(updatedCustomer.isEmployed());
            currentCustomer.setCompanyName(updatedCustomer.getCompanyName());
            currentCustomer.setCompanyAddress(updatedCustomer.getCompanyAddress());

            return bankingDAO.updateCustomer(currentCustomer);
        }
        return false;
    }

    public boolean updateCustomerPassword(String currentPassword, String newPassword) {
        if (currentCustomer != null && currentCustomer.getPassword().equals(currentPassword)) {
            currentCustomer.setPassword(newPassword);
            return bankingDAO.updateCustomerPassword(currentCustomer.getId(), newPassword);
        }
        return false;
    }

    // Admin customer management methods
    public List<Customer> getAllCustomers() {
        if (isAdminMode) {
            return bankingDAO.getAllCustomers();
        }
        throw new SecurityException("Admin access required");
    }

    public Customer getCustomerById(String customerId) {
        if (isAdminMode) {
            return bankingDAO.getCustomerById(customerId);
        }
        throw new SecurityException("Admin access required");
    }

    public boolean updateCustomerAsAdmin(Customer customer) {
        if (isAdminMode) {
            return bankingDAO.updateCustomer(customer);
        }
        throw new SecurityException("Admin access required");
    }

    public boolean deleteCustomerAsAdmin(String customerId) {
        if (isAdminMode) {
            return bankingDAO.deleteCustomer(customerId);
        }
        throw new SecurityException("Admin access required");
    }

    public List<Customer> searchCustomers(String searchTerm) {
        if (isAdminMode) {
            return bankingDAO.searchCustomers(searchTerm);
        }
        throw new SecurityException("Admin access required");
    }

    // Account management
    public Account openAccount(String accountType, double initialDeposit, String branch) {
        if (currentCustomer == null) return null;

        String accountNumber = bankingDAO.generateAccountNumber(accountType);
        Account account = null;

        try {
            switch (accountType) {
                case "SAVINGS":
                    account = new Savings(accountNumber, currentCustomer.getId(), initialDeposit, branch);
                    break;
                case "INVESTMENT":
                    if (initialDeposit < Investment.getMinOpeningBalance()) {
                        throw new IllegalArgumentException("Investment account requires minimum BWP 500.00");
                    }
                    account = new Investment(accountNumber, currentCustomer.getId(), initialDeposit, branch);
                    break;
                case "CHEQUE":
                    if (!currentCustomer.isEmployed()) {
                        throw new IllegalArgumentException("Cheque account requires employment information");
                    }
                    account = new Cheque(accountNumber, currentCustomer.getId(), initialDeposit, branch);
                    break;
            }

            if (account != null && bankingDAO.addAccount(account)) {
                // Record initial deposit transaction
                Transaction transaction = new Transaction(
                        UUID.randomUUID().toString(),
                        accountNumber,
                        "DEPOSIT",
                        initialDeposit,
                        "Account opening deposit"
                );
                transaction.setBalanceAfter(account.getBalance());
                bankingDAO.addTransaction(transaction);

                return account;
            }
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Account> getCustomerAccounts() {
        if (currentCustomer != null) {
            return bankingDAO.getAccountsByCustomer(currentCustomer.getId());
        }
        return List.of();
    }

    // Admin account management
    public List<Account> getAllAccounts() {
        if (isAdminMode) {
            return bankingDAO.getAllAccounts();
        }
        throw new SecurityException("Admin access required");
    }

    public boolean updateAccountAsAdmin(Account account) {
        if (isAdminMode) {
            return bankingDAO.updateAccount(account);
        }
        throw new SecurityException("Admin access required");
    }

    public boolean deleteAccountAsAdmin(String accountNumber) {
        if (isAdminMode) {
            return bankingDAO.deleteAccount(accountNumber);
        }
        throw new SecurityException("Admin access required");
    }

    // Transaction methods
    public boolean deposit(String accountNumber, double amount) {
        Account account = bankingDAO.getAccountByNumber(accountNumber);
        if (account != null && account.canDeposit() && amount > 0) {
            double oldBalance = account.getBalance();
            account.deposit(amount);
            if (bankingDAO.updateAccountBalance(accountNumber, account.getBalance())) {
                Transaction transaction = new Transaction(
                        UUID.randomUUID().toString(),
                        accountNumber,
                        "DEPOSIT",
                        amount,
                        "Cash deposit"
                );
                transaction.setBalanceAfter(account.getBalance());
                return bankingDAO.addTransaction(transaction);
            }
        }
        return false;
    }

    public boolean withdraw(String accountNumber, double amount) {
        Account account = bankingDAO.getAccountByNumber(accountNumber);
        if (account != null && account.canWithdraw() && account.withdraw(amount)) {
            if (bankingDAO.updateAccountBalance(accountNumber, account.getBalance())) {
                Transaction transaction = new Transaction(
                        UUID.randomUUID().toString(),
                        accountNumber,
                        "WITHDRAWAL",
                        amount,
                        "Cash withdrawal"
                );
                transaction.setBalanceAfter(account.getBalance());
                return bankingDAO.addTransaction(transaction);
            }
        }
        return false;
    }

    public void applyMonthlyInterest() {
        if (currentCustomer != null || isAdminMode) {
            List<Account> accounts = isAdminMode ? bankingDAO.getAllAccounts() : getCustomerAccounts();
            for (Account account : accounts) {
                if (account.getInterestRate() > 0) {
                    double oldBalance = account.getBalance();
                    account.applyInterest();
                    double interestAmount = account.getBalance() - oldBalance;

                    if (interestAmount > 0) {
                        bankingDAO.updateAccountBalance(account.getAccountNumber(), account.getBalance());

                        Transaction transaction = new Transaction(
                                UUID.randomUUID().toString(),
                                account.getAccountNumber(),
                                "INTEREST",
                                interestAmount,
                                "Monthly interest payment"
                        );
                        transaction.setBalanceAfter(account.getBalance());
                        bankingDAO.addTransaction(transaction);
                    }
                }
            }
        }
    }

    public List<Transaction> getAccountTransactions(String accountNumber) {
        return bankingDAO.getTransactionsByAccount(accountNumber);
    }

    // Transfer between accounts
    public boolean transfer(String fromAccountNumber, String toAccountNumber, double amount, String description) {
        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        Account fromAccount = bankingDAO.getAccountByNumber(fromAccountNumber);
        Account toAccount = bankingDAO.getAccountByNumber(toAccountNumber);

        if (fromAccount == null || toAccount == null) {
            throw new IllegalArgumentException("One or both accounts not found");
        }

        if (!fromAccount.canWithdraw()) {
            throw new IllegalArgumentException("Source account does not allow withdrawals");
        }

        if (!toAccount.canDeposit()) {
            throw new IllegalArgumentException("Destination account does not allow deposits");
        }

        if (fromAccount.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient funds for transfer");
        }

        // Perform transfer
        if (fromAccount.withdraw(amount)) {
            toAccount.deposit(amount);

            bankingDAO.updateAccountBalance(fromAccountNumber, fromAccount.getBalance());
            bankingDAO.updateAccountBalance(toAccountNumber, toAccount.getBalance());

            // Record transactions
            Transaction withdrawalTransaction = new Transaction(
                    UUID.randomUUID().toString(),
                    fromAccountNumber,
                    "TRANSFER_OUT",
                    amount,
                    "Transfer to " + toAccountNumber + ": " + description
            );
            withdrawalTransaction.setBalanceAfter(fromAccount.getBalance());

            Transaction depositTransaction = new Transaction(
                    UUID.randomUUID().toString(),
                    toAccountNumber,
                    "TRANSFER_IN",
                    amount,
                    "Transfer from " + fromAccountNumber + ": " + description
            );
            depositTransaction.setBalanceAfter(toAccount.getBalance());

            return bankingDAO.addTransaction(withdrawalTransaction) &&
                    bankingDAO.addTransaction(depositTransaction);
        }

        return false;
    }

    // Statistics and Reports
    public double getTotalBankBalance() {
        if (isAdminMode) {
            return bankingDAO.getTotalBankBalance();
        }
        throw new SecurityException("Admin access required");
    }

    public int getTotalCustomersCount() {
        if (isAdminMode) {
            return bankingDAO.getTotalCustomers();
        }
        throw new SecurityException("Admin access required");
    }

    public int getTotalAccountsCount() {
        if (isAdminMode) {
            return bankingDAO.getTotalAccounts();
        }
        throw new SecurityException("Admin access required");
    }
}