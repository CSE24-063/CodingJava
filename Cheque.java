// src/main/java/com/banking/model/ChequeAccount.java
package com.banking.model;

public class Cheque extends Account {

    public Cheque(String accountNumber, String customerId, double balance, String branch) {
        super(accountNumber, customerId, balance, branch);
        this.interestRate = 0.00; // No interest for cheque accounts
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
        return "CHEQUE";
    }
}