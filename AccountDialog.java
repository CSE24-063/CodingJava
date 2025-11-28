// src/main/java/com/banking/view/dialogs/AccountDialog.java
package com.banking.view.dialogs;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class AccountDialog {
    private Dialog<AccountData> dialog;
    private ComboBox<String> accountTypeCombo;
    private TextField initialDepositField;
    private TextField branchField;
    private Label minDepositLabel;
    private ButtonType openButton;

    public AccountDialog() {
        createDialog();
    }

    private void createDialog() {
        dialog = new Dialog<>();
        dialog.setTitle("Open New Account");
        dialog.setHeaderText("Create a new bank account");

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(10));

        accountTypeCombo = new ComboBox<>();
        accountTypeCombo.setItems(FXCollections.observableArrayList(
                "SAVINGS", "INVESTMENT", "CHEQUE"
        ));
        accountTypeCombo.setPromptText("Select account type");

        initialDepositField = new TextField();
        initialDepositField.setPromptText("Enter initial deposit amount");

        branchField = new TextField();
        branchField.setPromptText("Enter branch name");
        branchField.setText("Main Branch");

        minDepositLabel = new Label("Minimum deposit: BWP 0.00");
        minDepositLabel.setStyle("-fx-text-fill: #667eea; -fx-font-weight: bold;");

        // Add listener to account type combo
        accountTypeCombo.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> updateMinDepositLabel(newVal));

        grid.add(new Label("Account Type*:"), 0, 0);
        grid.add(accountTypeCombo, 1, 0);
        grid.add(new Label("Initial Deposit*:"), 0, 1);
        grid.add(initialDepositField, 1, 1);
        grid.add(new Label("Branch:"), 0, 2);
        grid.add(branchField, 1, 2);
        grid.add(minDepositLabel, 1, 3);

        // Add account type descriptions
        VBox descriptions = new VBox(10);
        descriptions.setStyle("-fx-background-color: #f7fafc; -fx-padding: 15; -fx-background-radius: 10;");

        Label descTitle = new Label("Account Types:");
        descTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #2d3748;");

        Label savingsDesc = new Label("• SAVINGS: Earn 0.05% monthly interest. No withdrawals allowed.");
        savingsDesc.setStyle("-fx-text-fill: #4a5568; -fx-font-size: 12;");

        Label investmentDesc = new Label("• INVESTMENT: Earn 5% monthly interest. Min BWP 500.00 deposit. Withdrawals allowed.");
        investmentDesc.setStyle("-fx-text-fill: #4a5568; -fx-font-size: 12;");

        Label chequeDesc = new Label("• CHEQUE: No interest. For salary deposits. Employment required.");
        chequeDesc.setStyle("-fx-text-fill: #4a5568; -fx-font-size: 12;");

        descriptions.getChildren().addAll(descTitle, savingsDesc, investmentDesc, chequeDesc);

        content.getChildren().addAll(grid, descriptions);
        dialog.getDialogPane().setContent(content);

        openButton = new ButtonType("Open Account", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(openButton, cancelButton);

        // Setup validation
        setupValidation();

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == openButton) {
                try {
                    double deposit = Double.parseDouble(initialDepositField.getText());
                    if (deposit <= 0) {
                        showAlert("Invalid Amount", "Initial deposit must be greater than 0.");
                        return null;
                    }

                    return new AccountData(
                            accountTypeCombo.getValue(),
                            deposit,
                            branchField.getText().trim()
                    );
                } catch (NumberFormatException e) {
                    showAlert("Invalid Amount", "Please enter a valid number for the deposit amount.");
                    return null;
                }
            }
            return null;
        });
    }

    private void setupValidation() {
        // Get the open button and disable it initially
        javafx.scene.Node openButtonNode = dialog.getDialogPane().lookupButton(openButton);
        openButtonNode.setDisable(true);

        // Add listeners to enable/disable the button based on validation
        accountTypeCombo.valueProperty().addListener((obs, oldVal, newVal) -> validateForm());
        initialDepositField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        branchField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
    }

    private void validateForm() {
        boolean isValid = accountTypeCombo.getValue() != null &&
                !initialDepositField.getText().trim().isEmpty() &&
                !branchField.getText().trim().isEmpty();

        javafx.scene.Node openButtonNode = dialog.getDialogPane().lookupButton(openButton);
        openButtonNode.setDisable(!isValid);
    }

    private void updateMinDepositLabel(String accountType) {
        if (accountType == null) {
            minDepositLabel.setText("Minimum deposit: BWP 0.00");
        } else {
            switch (accountType) {
                case "SAVINGS":
                    minDepositLabel.setText("Minimum deposit: BWP 0.00");
                    break;
                case "INVESTMENT":
                    minDepositLabel.setText("Minimum deposit: BWP 500.00");
                    break;
                case "CHEQUE":
                    minDepositLabel.setText("Minimum deposit: BWP 0.00 (Employment required)");
                    break;
            }
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public AccountData showAndWait() {
        return dialog.showAndWait().orElse(null);
    }

    public void clearFields() {
        accountTypeCombo.getSelectionModel().clearSelection();
        initialDepositField.clear();
        branchField.setText("Main Branch");
    }

    // Data transfer object for account data
    public static class AccountData {
        public final String accountType;
        public final double initialDeposit;
        public final String branch;

        public AccountData(String accountType, double initialDeposit, String branch) {
            this.accountType = accountType;
            this.initialDeposit = initialDeposit;
            this.branch = branch;
        }
    }
}