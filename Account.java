// src/main/java/com/banking/model/Account.java
package com.banking.model;

import java.time.LocalDate;

public abstract class Account {
    protected String accountNumber;
    protected String customerId;
    protected double balance;
    protected double interestRate;
    protected LocalDate openingDate;
    protected String branch;
    protected String status;

    public Account(String accountNumber, String customerId, double balance, String branch) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.balance = balance;
        this.openingDate = LocalDate.now();
        this.branch = branch;
        this.status = "ACTIVE";
    }

    // Abstract methods
    public abstract boolean canWithdraw();
    public abstract boolean canDeposit();
    public abstract String getAccountType();

    // Concrete methods
    public void deposit(double amount) {
        if (amount > 0 && canDeposit()) {
            balance += amount;
        }
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && canWithdraw() && balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    public void applyInterest() {
        if (interestRate > 0) {
            double interest = balance * interestRate;
            balance += interest;
        }
    }

    // Getters and setters
    public String getAccountNumber() { return accountNumber; }
    public String getCustomerId() { return customerId; }
    public double getBalance() { return balance; }
    public double getInterestRate() { return interestRate; }
    public LocalDate getOpeningDate() { return openingDate; }
    public String getBranch() { return branch; }
    public String getStatus() { return status; }

    public void setBalance(double balance) { this.balance = balance; }
    public void setStatus(String status) { this.status = status; }

    public String getFormattedBalance() {
        return String.format("BWP %.2f", balance);
    }
}