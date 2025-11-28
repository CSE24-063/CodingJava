// src/main/java/com/banking/view/dialogs/RegistrationDialog.java
package com.banking.view.dialogs;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class RegistrationDialog {
    private Dialog<RegistrationData> dialog;
    private TextField firstNameField;
    private TextField lastNameField;
    private TextField emailField;
    private TextField phoneField;
    private TextArea addressField;
    private PasswordField passwordField;
    private PasswordField confirmPasswordField;
    private CheckBox employedCheck;
    private TextField companyField;
    private TextField companyAddressField;
    private ButtonType registerButton;

    public RegistrationDialog() {
        createDialog();
    }

    private void createDialog() {
        dialog = new Dialog<>();
        dialog.setTitle("Create New Account");
        dialog.setHeaderText("Secure Banking");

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
        firstNameField.setPromptText("Enter first name");

        lastNameField = new TextField();
        lastNameField.setPromptText("Enter last name");

        emailField = new TextField();
        emailField.setPromptText("Enter email address");

        phoneField = new TextField();
        phoneField.setPromptText("Enter phone number");

        addressField = new TextArea();
        addressField.setPromptText("Enter your address");
        addressField.setPrefRowCount(3);

        personalGrid.add(new Label("First Name*:"), 0, 0);
        personalGrid.add(firstNameField, 1, 0);
        personalGrid.add(new Label("Last Name*:"), 0, 1);
        personalGrid.add(lastNameField, 1, 1);
        personalGrid.add(new Label("Email*:"), 0, 2);
        personalGrid.add(emailField, 1, 2);
        personalGrid.add(new Label("Phone:"), 0, 3);
        personalGrid.add(phoneField, 1, 3);
        personalGrid.add(new Label("Address:"), 0, 4);
        personalGrid.add(addressField, 1, 4);
        GridPane.setColumnSpan(addressField, 1);

        // Security Information Section
        Label securityLabel = new Label("Security Information");
        securityLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #2d3748;");

        GridPane securityGrid = new GridPane();
        securityGrid.setHgap(15);
        securityGrid.setVgap(15);
        securityGrid.setPadding(new Insets(10));

        passwordField = new PasswordField();
        passwordField.setPromptText("Create a strong password");

        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm your password");

        securityGrid.add(new Label("Password*:"), 0, 0);
        securityGrid.add(passwordField, 1, 0);
        securityGrid.add(new Label("Confirm Password*:"), 0, 1);
        securityGrid.add(confirmPasswordField, 1, 1);

        // Employment Information Section
        Label employmentLabel = new Label("Employment Information");
        employmentLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #2d3748;");

        GridPane employmentGrid = new GridPane();
        employmentGrid.setHgap(15);
        employmentGrid.setVgap(15);
        employmentGrid.setPadding(new Insets(10));

        employedCheck = new CheckBox("I am currently employed");
        companyField = new TextField();
        companyField.setPromptText("Company name");
        companyAddressField = new TextField();
        companyAddressField.setPromptText("Company address");

        companyField.setDisable(true);
        companyAddressField.setDisable(true);

        employedCheck.selectedProperty().addListener((obs, oldVal, newVal) -> {
            companyField.setDisable(!newVal);
            companyAddressField.setDisable(!newVal);
            if (!newVal) {
                companyField.clear();
                companyAddressField.clear();
            }
        });

        employmentGrid.add(employedCheck, 0, 0, 2, 1);
        employmentGrid.add(new Label("Company:"), 0, 1);
        employmentGrid.add(companyField, 1, 1);
        employmentGrid.add(new Label("Company Address:"), 0, 2);
        employmentGrid.add(companyAddressField, 1, 2);

        content.getChildren().addAll(
                personalInfoLabel, personalGrid,
                securityLabel, securityGrid,
                employmentLabel, employmentGrid
        );

        dialog.getDialogPane().setContent(content);

        registerButton = new ButtonType("Create Account", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(registerButton, cancelButton);

        // Add validation listener
        setupValidation();

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == registerButton) {
                // Validate passwords match
                if (!passwordField.getText().equals(confirmPasswordField.getText())) {
                    showAlert("Password Mismatch", "Passwords do not match. Please try again.");
                    return null;
                }

                // Validate password strength
                if (passwordField.getText().length() < 6) {
                    showAlert("Weak Password", "Password must be at least 6 characters long.");
                    return null;
                }

                return new RegistrationData(
                        firstNameField.getText().trim(),
                        lastNameField.getText().trim(),
                        emailField.getText().trim(),
                        phoneField.getText().trim(),
                        addressField.getText().trim(),
                        passwordField.getText(),
                        employedCheck.isSelected(),
                        companyField.getText().trim(),
                        companyAddressField.getText().trim()
                );
            }
            return null;
        });
    }

    private void setupValidation() {
        // Get the register button and disable it initially
        javafx.scene.Node registerButtonNode = dialog.getDialogPane().lookupButton(registerButton);
        registerButtonNode.setDisable(true);

        // Add listeners to enable/disable the button based on validation
        firstNameField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        lastNameField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        emailField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
        confirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> validateForm());
    }

    private void validateForm() {
        boolean isValid = !firstNameField.getText().trim().isEmpty() &&
                !lastNameField.getText().trim().isEmpty() &&
                !emailField.getText().trim().isEmpty() &&
                !passwordField.getText().isEmpty() &&
                !confirmPasswordField.getText().isEmpty();

        javafx.scene.Node registerButtonNode = dialog.getDialogPane().lookupButton(registerButton);
        registerButtonNode.setDisable(!isValid);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public RegistrationData showAndWait() {
        return dialog.showAndWait().orElse(null);
    }

    public void clearFields() {
        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        phoneField.clear();
        addressField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
        employedCheck.setSelected(false);
        companyField.clear();
        companyAddressField.clear();
    }

    // Data transfer object for registration data
    public static class RegistrationData {
        public final String firstName;
        public final String lastName;
        public final String email;
        public final String phone;
        public final String address;
        public final String password;
        public final boolean isEmployed;
        public final String companyName;
        public final String companyAddress;

        public RegistrationData(String firstName, String lastName, String email,
                                String phone, String address, String password,
                                boolean isEmployed, String companyName, String companyAddress) {
            this.firstName = firstName;
            this.lastName = lastName;
            this.email = email;
            this.phone = phone;
            this.address = address;
            this.password = password;
            this.isEmployed = isEmployed;
            this.companyName = companyName;
            this.companyAddress = companyAddress;
        }
    }
}