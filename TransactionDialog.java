// src/main/java/com/banking/view/dialogs/TransactionDialog.java
package com.banking.view.dialogs;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class TransactionDialog {
    private Dialog<TransactionData> dialog;
    private ComboBox<String> accountCombo;
    private TextField amountField;
    private TextArea descriptionField;
    private String transactionType;
    private ButtonType actionButton;

    public TransactionDialog(String transactionType) {
        this.transactionType = transactionType;
        createDialog();
    }

    private void createDialog() {
        dialog = new Dialog<>();
        dialog.setTitle(transactionType + " Funds");
        dialog.setHeaderText(transactionType + " Money");

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(10));

        accountCombo = new ComboBox<>();
        accountCombo.setPromptText("Select account");

        amountField = new TextField();
        amountField.setPromptText("Enter amount");

        descriptionField = new TextArea();
        descriptionField.setPromptText("Enter description (optional)");
        descriptionField.setPrefRowCount(3);

        grid.add(new Label("Account*:"), 0, 0);
        grid.add(accountCombo, 1, 0);
        grid.add(new Label("Amount*:"), 0, 1);
        grid.add(amountField, 1, 1);
        grid.add(new Label("Description:"), 0, 2);
        grid.add(descriptionField, 1, 2);
        GridPane.setColumnSpan(descriptionField, 1);

        content.getChildren().add(grid);
        dialog.getDialogPane().setContent(content);

        actionButton = new ButtonType(transactionType, ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(actionButton, cancelButton);

        // Setup validation
        setupValidation();

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == actionButton) {
                try {
                    double amount = Double.parseDouble(amountField.getText());
                    if (amount <= 0) {
                        showAlert("Invalid Amount", "Amount must be greater than 0.");
                        return null;
                    }

                    return new TransactionData(
                            accountCombo.getValue(),
                            amount,
                            descriptionField.getText().trim()
                    );
                } catch (NumberFormatException e) {
                    showAlert("Invalid Amount", "Please enter a valid number for the amount.");
                    return null;
                }
            }
            return null;
        });
    }

    private void setupValidation() {
        // Get the action button and disable it initially
        javafx.scene.Node actionButtonNode = dialog.getDialogPane().lookupButton(actionButton);
        actionButtonNode.setDisable(true);

        // Add listeners to enable/disable the button based on validation
        accountCombo.valueProperty().addListener((obs, oldVal, newVal) -> validateForm());
        amountField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
    }

    private void validateForm() {
        boolean isValid = accountCombo.getValue() != null &&
                !amountField.getText().trim().isEmpty();

        javafx.scene.Node actionButtonNode = dialog.getDialogPane().lookupButton(actionButton);
        actionButtonNode.setDisable(!isValid);
    }

    public void setAccounts(java.util.List<String> accounts) {
        accountCombo.setItems(FXCollections.observableArrayList(accounts));
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public TransactionData showAndWait() {
        return dialog.showAndWait().orElse(null);
    }

    public void clearFields() {
        accountCombo.getSelectionModel().clearSelection();
        amountField.clear();
        descriptionField.clear();
    }

    // Data transfer object for transaction data
    public static class TransactionData {
        public final String accountNumber;
        public final double amount;
        public final String description;

        public TransactionData(String accountNumber, double amount, String description) {
            this.accountNumber = accountNumber;
            this.amount = amount;
            this.description = description;
        }
    }
}