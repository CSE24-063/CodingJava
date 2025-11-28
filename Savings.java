// src/main/java/com/banking/model/SavingsAccount.java
package com.banking.model;

public class Savings extends Account {

    public Savings(String accountNumber, String customerId, double balance, String branch) {
        super(accountNumber, customerId, balance, branch);
        this.interestRate = 0.0005; // 0.05% monthly
    }

    @Override
    public boolean canWithdraw() {
        return false; // Savings account doesn't allow withdrawals
    }

    @Override
    public boolean canDeposit() {
        return true;
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }
}