// src/main/java/com/banking/view/dialogs/TransferDialog.java
package com.banking.view.dialogs;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class TransferDialog {
    private Dialog<TransferData> dialog;
    private ComboBox<String> fromAccountCombo;
    private ComboBox<String> toAccountCombo;
    private TextField amountField;
    private TextArea descriptionField;
    private ButtonType transferButton;

    public TransferDialog() {
        createDialog();
    }

    private void createDialog() {
        dialog = new Dialog<>();
        dialog.setTitle("Transfer Funds");
        dialog.setHeaderText("Transfer money between accounts");

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(10));

        fromAccountCombo = new ComboBox<>();
        fromAccountCombo.setPromptText("Select source account");

        toAccountCombo = new ComboBox<>();
        toAccountCombo.setPromptText("Select destination account");

        amountField = new TextField();
        amountField.setPromptText("Enter transfer amount");

        descriptionField = new TextArea();
        descriptionField.setPromptText("Enter transfer description");
        descriptionField.setPrefRowCount(3);

        grid.add(new Label("From Account*:"), 0, 0);
        grid.add(fromAccountCombo, 1, 0);
        grid.add(new Label("To Account*:"), 0, 1);
        grid.add(toAccountCombo, 1, 1);
        grid.add(new Label("Amount*:"), 0, 2);
        grid.add(amountField, 1, 2);
        grid.add(new Label("Description:"), 0, 3);
        grid.add(descriptionField, 1, 3);
        GridPane.setColumnSpan(descriptionField, 1);

        content.getChildren().add(grid);
        dialog.getDialogPane().setContent(content);

        transferButton = new ButtonType("Transfer", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(transferButton, cancelButton);

        // Setup validation
        setupValidation();

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == transferButton) {
                try {
                    double amount = Double.parseDouble(amountField.getText());
                    if (amount <= 0) {
                        showAlert("Invalid Amount", "Transfer amount must be greater than 0.");
                        return null;
                    }

                    if (fromAccountCombo.getValue().equals(toAccountCombo.getValue())) {
                        showAlert("Invalid Transfer", "Cannot transfer to the same account.");
                        return null;
                    }

                    return new TransferData(
                            fromAccountCombo.getValue(),
                            toAccountCombo.getValue(),
                            amount,
                            descriptionField.getText().trim()
                    );
                } catch (NumberFormatException e) {
                    showAlert("Invalid Amount", "Please enter a valid number for the transfer amount.");
                    return null;
                }
            }
            return null;
        });
    }

    private void setupValidation() {
        // Get the transfer button and disable it initially
        javafx.scene.Node transferButtonNode = dialog.getDialogPane().lookupButton(transferButton);
        transferButtonNode.setDisable(true);

        // Add listeners to enable/disable the button based on validation
        fromAccountCombo.valueProperty().addListener((obs, oldVal, newVal) -> validateForm());
        toAccountCombo.valueProperty().addListener((obs, oldVal, newVal) -> validateForm());
        amountField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
    }

    private void validateForm() {
        boolean isValid = fromAccountCombo.getValue() != null &&
                toAccountCombo.getValue() != null &&
                !amountField.getText().trim().isEmpty();

        javafx.scene.Node transferButtonNode = dialog.getDialogPane().lookupButton(transferButton);
        transferButtonNode.setDisable(!isValid);
    }

    public void setAccounts(java.util.List<String> accounts) {
        fromAccountCombo.setItems(FXCollections.observableArrayList(accounts));
        toAccountCombo.setItems(FXCollections.observableArrayList(accounts));
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public TransferData showAndWait() {
        return dialog.showAndWait().orElse(null);
    }

    public void clearFields() {
        fromAccountCombo.getSelectionModel().clearSelection();
        toAccountCombo.getSelectionModel().clearSelection();
        amountField.clear();
        descriptionField.clear();
    }

    // Data transfer object for transfer data
    public static class TransferData {
        public final String fromAccount;
        public final String toAccount;
        public final double amount;
        public final String description;

        public TransferData(String fromAccount, String toAccount, double amount, String description) {
            this.fromAccount = fromAccount;
            this.toAccount = toAccount;
            this.amount = amount;
            this.description = description;
        }
    }
}