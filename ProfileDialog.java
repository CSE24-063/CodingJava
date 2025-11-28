// src/main/java/com/banking/view/dialogs/ProfileDialog.java
package com.banking.view.dialogs;

import com.banking.model.Customer;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class ProfileDialog {
    private Dialog<Customer> dialog;
    private TextField firstNameField;
    private TextField lastNameField;
    private TextField emailField;
    private TextField phoneField;
    private TextArea addressField;
    private CheckBox employedCheck;
    private TextField companyField;
    private TextField companyAddressField;
    private ButtonType saveButton;

    public ProfileDialog() {
        createDialog();
    }

    private void createDialog() {
        dialog = new Dialog<>();
        dialog.setTitle("Edit Profile");
        dialog.setHeaderText("Update your personal information");

        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        // Personal Information Section
        Label personalInfoLabel = new Label("Personal Information");
        personalInfoLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #2d3748;");

        GridPane personalGrid = new GridPane();
        personalGrid.setHgap(15);
        personalGrid.setVgap(15);
        personalGrid.setPadding(new Insets(10));

        firstNameField = new TextField();
        lastNameField = new TextField();
        emailField = new TextField();
        phoneField = new TextField();
        addressField = new TextArea();
        addressField.setPrefRowCount(3);

        personalGrid.add(new Label("First Name:"), 0, 0);
        personalGrid.add(firstNameField, 1, 0);
        personalGrid.add(new Label("Last Name:"), 0, 1);
        personalGrid.add(lastNameField, 1, 1);
        personalGrid.add(new Label("Email:"), 0, 2);
        personalGrid.add(emailField, 1, 2);
        personalGrid.add(new Label("Phone:"), 0, 3);
        personalGrid.add(phoneField, 1, 3);
        personalGrid.add(new Label("Address:"), 0, 4);
        personalGrid.add(addressField, 1, 4);
        GridPane.setColumnSpan(addressField, 1);

        // Employment Information Section
        Label employmentLabel = new Label("Employment Information");
        employmentLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #2d3748;");

        GridPane employmentGrid = new GridPane();
        employmentGrid.setHgap(15);
        employmentGrid.setVgap(15);
        employmentGrid.setPadding(new Insets(10));

        employedCheck = new CheckBox("Currently Employed");
        companyField = new TextField();
        companyAddressField = new TextField();

        companyField.setDisable(true);
        companyAddressField.setDisable(true);

        employedCheck.selectedProperty().addListener((obs, oldVal, newVal) -> {
            companyField.setDisable(!newVal);
            companyAddressField.setDisable(!newVal);
        });

        employmentGrid.add(employedCheck, 0, 0, 2, 1);
        employmentGrid.add(new Label("Company:"), 0, 1);
        employmentGrid.add(companyField, 1, 1);
        employmentGrid.add(new Label("Company Address:"), 0, 2);
        employmentGrid.add(companyAddressField, 1, 2);

        content.getChildren().addAll(personalInfoLabel, personalGrid, employmentLabel, employmentGrid);
        dialog.getDialogPane().setContent(content);

        saveButton = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, cancelButton);

        // Setup validation
        setupValidation();

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButton) {
                return createCustomerFromFields();
            }
            return null;
        });
    }

    private void setupValidation() {
        // Get the save button and disable it initially
        javafx.scene.Node saveButtonNode = dialog.getDialogPane().lookupButton(saveButton);
        saveButtonNode.setDisable(true);

        // Add listeners to enable/disable the button based on validation
        firstNameField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        lastNameField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        emailField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
    }

    private void validateForm() {
        boolean isValid = !firstNameField.getText().trim().isEmpty() &&
                !lastNameField.getText().trim().isEmpty() &&
                !emailField.getText().trim().isEmpty();

        javafx.scene.Node saveButtonNode = dialog.getDialogPane().lookupButton(saveButton);
        saveButtonNode.setDisable(!isValid);
    }

    public void setCustomerData(Customer customer) {
        firstNameField.setText(customer.getFirstName());
        lastNameField.setText(customer.getLastName());
        emailField.setText(customer.getEmail());
        phoneField.setText(customer.getPhone());
        addressField.setText(customer.getAddress());
        employedCheck.setSelected(customer.isEmployed());
        companyField.setText(customer.getCompanyName());
        companyAddressField.setText(customer.getCompanyAddress());
    }

    private Customer createCustomerFromFields() {
        Customer customer = new Customer("temp", firstNameField.getText(), lastNameField.getText(),
                emailField.getText(), phoneField.getText(), addressField.getText(), "");
        customer.setEmployed(employedCheck.isSelected());
        customer.setCompanyName(companyField.getText());
        customer.setCompanyAddress(companyAddressField.getText());
        return customer;
    }

    public Customer showAndWait() {
        return dialog.showAndWait().orElse(null);
    }
}