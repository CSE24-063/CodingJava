// src/main/java/com/banking/model/InvestmentAccount.java
package com.banking.model;

public class Investment extends Account {
    private static final double MIN_OPENING_BALANCE = 500.00;

    public Investment(String accountNumber, String customerId, double balance, String branch) {
        super(accountNumber, customerId, balance, branch);
        if (balance < MIN_OPENING_BALANCE) {
            throw new IllegalArgumentException("Investment account requires minimum BWP 500.00 opening balance");
        }
        this.interestRate = 0.05; // 5% monthly
    }

    @Override
    public boolean canWithdraw() {
        return true;
    }

    @Override
    public boolean canDeposit() {
        return true;
    }

    @Override
    public String getAccountType() {
        return "INVESTMENT";
    }

    public static double getMinOpeningBalance() {
        return MIN_OPENING_BALANCE;
    }
}