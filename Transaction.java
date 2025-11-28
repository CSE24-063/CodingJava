// src/main/java/com/banking/model/Transaction.java
package com.banking.model;

import java.time.LocalDateTime;

public class Transaction {
    private String id;
    private String accountNumber;
    private String type; // DEPOSIT, WITHDRAWAL, INTEREST, TRANSFER
    private double amount;
    private LocalDateTime transactionDate;
    private String description;
    private Double balanceAfter;

    public Transaction(String id, String accountNumber, String type, double amount, String description) {
        this.id = id;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.transactionDate = LocalDateTime.now();
        this.description = description;
    }

    // Getters
    public String getId() { return id; }
    public String getAccountNumber() { return accountNumber; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
    public String getDescription() { return description; }
    public Double getBalanceAfter() { return balanceAfter; }

    public void setBalanceAfter(Double balanceAfter) { this.balanceAfter = balanceAfter; }

    public String getFormattedAmount() {
        return String.format("BWP %.2f", amount);
    }

    public String getFormattedBalanceAfter() {
        return balanceAfter != null ? String.format("BWP %.2f", balanceAfter) : "N/A";
    }
}