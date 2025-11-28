// src/main/java/com/banking/controller/UIController.java
package com.banking.controller; // Fixed package name (lowercase 'c')

import com.banking.model.Customer;
import com.banking.model.Account;
import com.banking.view.Login;
import com.banking.view.Dashboard;
import com.banking.view.dialogs.*;
import javafx.collections.FXCollections;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.stream.Collectors;

public class UIController {
    private Stage primaryStage;
    private com.banking.controller.BankingController bankingController;
    private Login loginView;
    private Dashboard dashboardView;

    public UIController(Stage primaryStage, com.banking.controller.BankingController bankingController) {
        this.primaryStage = primaryStage;
        this.bankingController = bankingController;
        initializeViews();
    }

    private void initializeViews() {
        loginView = new Login();
        dashboardView = new Dashboard();

        setupLoginViewHandlers();
        setupDashboardViewHandlers();
    }

    private void setupLoginViewHandlers() {
        loginView.setOnLoginHandler(this::handleLogin);
        loginView.setOnRegisterHandler(this::handleRegistration);
        loginView.setOnForgotPasswordHandler(this::handleForgotPassword);
    }

    private void setupDashboardViewHandlers() {
        dashboardView.setOnLogoutHandler(this::handleLogout);
        dashboardView.setOnOpenAccountHandler(this::handleOpenAccount);
        dashboardView.setOnDepositHandler(this::handleDeposit);
        dashboardView.setOnWithdrawHandler(this::handleWithdraw);
        dashboardView.setOnTransferHandler(this::handleTransfer);
        dashboardView.setOnApplyInterestHandler(this::handleApplyInterest);
        dashboardView.setOnRefreshHandler(this::handleRefresh);
        dashboardView.setOnAccountSelectedHandler(this::handleAccountSelected);
        dashboardView.setOnProfileHandler(this::handleProfile);
    }

    private void handleLogin() {
        String email = loginView.getEmail();
        String password = loginView.getPassword();

        if (email.isEmpty() || password.isEmpty()) {
            loginView.showError("Please enter both email and password.");
            return;
        }

        if (bankingController.login(email, password)) {
            loginView.showSuccess("Login successful!");
            showDashboard();
        } else {
            loginView.showError("Invalid email or password.");
        }
    }

    private void handleRegistration() {
        RegistrationDialog dialog = new RegistrationDialog();
        RegistrationDialog.RegistrationData data = dialog.showAndWait();

        if (data != null) {
            if (data.firstName.isEmpty() || data.lastName.isEmpty() || data.email.isEmpty() || data.password.isEmpty()) {
                loginView.showError("Please fill in all required fields.");
                return;
            }

            try {
                boolean success = bankingController.registerCustomer(
                        data.firstName, data.lastName, data.email, data.phone,
                        data.address, data.password, data.isEmployed,
                        data.companyName, data.companyAddress
                );

                if (success) {
                    loginView.showSuccess("Registration successful! Please login.");
                    loginView.clearFields();
                }
            } catch (IllegalArgumentException e) {
                loginView.showError(e.getMessage());
            }
        }
    }

    private void handleForgotPassword() {
        loginView.showError("Please contact customer support to reset your password.");
    }

    private void handleLogout() {
        bankingController.logout();
        showLogin();
    }

    private void handleProfile() {
        ProfileDialog dialog = new ProfileDialog();
        Customer currentCustomer = bankingController.getCurrentCustomer();

        if (currentCustomer != null) {
            dialog.setCustomerData(currentCustomer);
            Customer updatedCustomer = dialog.showAndWait();

            if (updatedCustomer != null) {
                boolean success = bankingController.updateCustomerProfile(updatedCustomer);
                if (success) {
                    dashboardView.showAlert("Success", "Profile updated successfully!");
                    updateDashboardWelcome();
                } else {
                    dashboardView.showAlert("Error", "Failed to update profile.");
                }
            }
        }
    }

    private void handleOpenAccount() {
        AccountDialog dialog = new AccountDialog();
        AccountDialog.AccountData data = dialog.showAndWait();

        if (data != null) {
            try {
                Account newAccount = bankingController.openAccount(
                        data.accountType, data.initialDeposit, data.branch
                );

                if (newAccount != null) {
                    dashboardView.showAlert("Success",
                            "Account created successfully!\nAccount Number: " + newAccount.getAccountNumber() +
                                    "\nType: " + newAccount.getAccountType() +
                                    "\nBalance: " + newAccount.getFormattedBalance());
                    loadDashboardData();
                }
            } catch (IllegalArgumentException e) {
                dashboardView.showAlert("Error", e.getMessage());
            }
        }
    }

    private void handleDeposit() {
        var accounts = bankingController.getCustomerAccounts().stream()
                .filter(Account::canDeposit)
                .map(Account::getAccountNumber)
                .collect(Collectors.toList());

        if (accounts.isEmpty()) {
            dashboardView.showAlert("Error", "No accounts available for deposit.");
            return;
        }

        TransactionDialog dialog = new TransactionDialog("DEPOSIT");
        dialog.setAccounts(accounts);
        TransactionDialog.TransactionData data = dialog.showAndWait();

        if (data != null) {
            boolean success = bankingController.deposit(data.accountNumber, data.amount);
            if (success) {
                dashboardView.showAlert("Success", "Deposit completed successfully!");
                loadDashboardData();
            } else {
                dashboardView.showAlert("Error", "Deposit failed. Please try again.");
            }
        }
    }

    private void handleWithdraw() {
        var accounts = bankingController.getCustomerAccounts().stream()
                .filter(Account::canWithdraw)
                .map(Account::getAccountNumber)
                .collect(Collectors.toList());

        if (accounts.isEmpty()) {
            dashboardView.showAlert("Error", "No accounts available for withdrawal.");
            return;
        }

        TransactionDialog dialog = new TransactionDialog("WITHDRAW");
        dialog.setAccounts(accounts);
        TransactionDialog.TransactionData data = dialog.showAndWait();

        if (data != null) {
            boolean success = bankingController.withdraw(data.accountNumber, data.amount);
            if (success) {
                dashboardView.showAlert("Success", "Withdrawal completed successfully!");
                loadDashboardData();
            } else {
                dashboardView.showAlert("Error", "Withdrawal failed. Insufficient funds or account restrictions.");
            }
        }
    }

    private void handleTransfer() {
        var accounts = bankingController.getCustomerAccounts().stream()
                .map(Account::getAccountNumber)
                .collect(Collectors.toList());

        if (accounts.size() < 2) {
            dashboardView.showAlert("Error", "You need at least 2 accounts to make transfers.");
            return;
        }

        TransferDialog dialog = new TransferDialog();
        dialog.setAccounts(accounts);
        TransferDialog.TransferData data = dialog.showAndWait();

        if (data != null) {
            try {
                boolean success = bankingController.transfer(
                        data.fromAccount, data.toAccount, data.amount, data.description
                );
                if (success) {
                    dashboardView.showAlert("Success", "Transfer completed successfully!");
                    loadDashboardData();
                } else {
                    dashboardView.showAlert("Error", "Transfer failed. Please check account balances and restrictions.");
                }
            } catch (IllegalArgumentException e) {
                dashboardView.showAlert("Error", e.getMessage());
            }
        }
    }

    private void handleApplyInterest() {
        bankingController.applyMonthlyInterest();
        dashboardView.showAlert("Success", "Monthly interest applied to all eligible accounts!");
        loadDashboardData();
    }

    private void handleRefresh() {
        loadDashboardData();
        dashboardView.showAlert("Success", "Data refreshed successfully!");
    }

    private void handleAccountSelected() {
        Account selectedAccount = dashboardView.getSelectedAccount();
        if (selectedAccount != null) {
            var transactions = bankingController.getAccountTransactions(selectedAccount.getAccountNumber());
            dashboardView.setTransactionsData(FXCollections.observableArrayList(transactions));
        }
    }

    private void showLogin() {
        Scene scene = primaryStage.getScene();
        if (scene == null) {
            scene = new Scene(loginView.getView(), 1200, 800);
            scene.getStylesheets().add(getClass().getResource("/modern-banking.css").toExternalForm());
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(loginView.getView());
        }
        loginView.clearFields();
    }

    private void showDashboard() {
        updateDashboardWelcome();
        loadDashboardData();

        Scene scene = primaryStage.getScene();
        scene.setRoot(dashboardView.getView());
    }

    private void updateDashboardWelcome() {
        Customer currentCustomer = bankingController.getCurrentCustomer();
        if (currentCustomer != null) {
            dashboardView.setWelcomeMessage("Welcome, " + currentCustomer.getFullName());
        }
    }

    private void loadDashboardData() {
        var accounts = bankingController.getCustomerAccounts();
        dashboardView.setAccountsData(FXCollections.observableArrayList(accounts));

        // Calculate total balance
        double totalBalance = accounts.stream().mapToDouble(Account::getBalance).sum();
        dashboardView.setTotalBalance(String.format("BWP %.2f", totalBalance));

        if (!accounts.isEmpty()) {
            var transactions = bankingController.getAccountTransactions(accounts.get(0).getAccountNumber());
            dashboardView.setTransactionsData(FXCollections.observableArrayList(transactions));
        }
    }

    public void showInitialView() {
        showLogin();
    }
}