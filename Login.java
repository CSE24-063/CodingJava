// src/main/java/com/banking/view/ModernLoginView.java
package com.banking.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class Login {
    private BorderPane root;
    private TextField emailField;
    private PasswordField passwordField;
    private Button loginButton;
    private Button registerButton;
    private Hyperlink forgotPasswordLink;

    // Event handlers
    private Runnable onLoginHandler;
    private Runnable onRegisterHandler;
    private Runnable onForgotPasswordHandler;

    public Login() {
        createView();
    }

    private void createView() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%);");

        // Main container
        HBox mainContainer = new HBox();
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setPadding(new Insets(40));

        // Left side - Branding
        VBox leftPanel = createLeftPanel();

        // Right side - Login Form
        VBox rightPanel = createLoginForm();

        mainContainer.getChildren().addAll(leftPanel, rightPanel);
        root.setCenter(mainContainer);

        setupEventHandlers();
    }

    private VBox createLeftPanel() {
        VBox leftPanel = new VBox(30);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPadding(new Insets(60));
        leftPanel.setMaxWidth(400);
        leftPanel.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 20;");

        // Bank Logo/Icon
        Label bankIcon = new Label("🏦");
        bankIcon.setStyle("-fx-font-size: 64px; -fx-padding: 20;");

        Label bankName = new Label("BANKING SYSTEM");
        bankName.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 32));
        bankName.setTextFill(Color.DARKSLATEBLUE);

        Label tagline = new Label("Secure • Reliable • Fast");
        tagline.setFont(Font.font("Segoe UI", FontWeight.EXTRA_BOLD, 16));
        tagline.setTextFill(Color.DARKSLATEBLUE);
        tagline.setOpacity(0.8);

        VBox features = new VBox(15);
        features.setAlignment(Pos.CENTER_LEFT);

        String[] featureList = {
                "✓ 24/7 Online Banking",
                "✓ Instant Transfers",
                "✓ High Interest Savings",
                "✓ Mobile Banking Ready",
                "✓ Advanced Security"
        };

        for (String feature : featureList) {
            Label featureLabel = new Label(feature);
            featureLabel.setFont(Font.font("Segoe UI", 14));
            featureLabel.setTextFill(Color.DARKSLATEBLUE);
            features.getChildren().add(featureLabel);
        }

        leftPanel.getChildren().addAll(bankIcon, bankName, tagline, features);
        return leftPanel;
    }

    private VBox createLoginForm() {
        VBox loginForm = new VBox(25);
        loginForm.setAlignment(Pos.CENTER);
        loginForm.setPadding(new Insets(60, 80, 60, 80));
        loginForm.setMaxWidth(450);
        loginForm.setStyle("-fx-background-color: white; -fx-background-radius: 25; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 25, 0, 0, 10);");

        Label welcomeLabel = new Label("Welcome Back");
        welcomeLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));
        welcomeLabel.setTextFill(Color.DARKSLATEBLUE);

        Label signInLabel = new Label("Sign in to your account");
        signInLabel.setFont(Font.font("Segoe UI", 14));
        signInLabel.setTextFill(Color.GRAY);

        VBox formFields = new VBox(20);
        formFields.setAlignment(Pos.CENTER);

        // Email Field
        VBox emailBox = new VBox(8);
        Label emailLabel = new Label("Email Address");
        emailLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 12));
        emailLabel.setTextFill(Color.DARKSLATEBLUE);

        emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setStyle("-fx-pref-height: 45px; -fx-font-size: 14px; -fx-background-radius: 10; -fx-border-radius: 10; -fx-padding: 0 15;");

        emailBox.getChildren().addAll(emailLabel, emailField);

        // Password Field
        VBox passwordBox = new VBox(8);
        Label passwordLabel = new Label("Password");
        passwordLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 12));
        passwordLabel.setTextFill(Color.DARKSLATEBLUE);

        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setStyle("-fx-pref-height: 45px; -fx-font-size: 14px; -fx-background-radius: 10; -fx-border-radius: 10; -fx-padding: 0 15;");

        passwordBox.getChildren().addAll(passwordLabel, passwordField);

        // Forgot Password
        HBox optionsBox = new HBox();
        optionsBox.setAlignment(Pos.CENTER_RIGHT);

        forgotPasswordLink = new Hyperlink("Forgot your password?");
        forgotPasswordLink.setStyle("-fx-text-fill: #667eea; -fx-font-size: 12;");

        optionsBox.getChildren().add(forgotPasswordLink);
// Login Button
        loginButton = new Button("SIGN IN");
        loginButton.setStyle(
                "-fx-background-color: #1877F2; " +  // Facebook blue background
                        "-fx-text-fill: #FFD580; " +  // warm golden text
                        "-fx-font-weight: bold; " +
                        "-fx-font-size: 14px; " +
                        "-fx-pref-height: 50px; " +
                        "-fx-pref-width: 300px; " +
                        "-fx-background-radius: 10;"
        );


        // Register Section
        HBox registerBox = new HBox(5);
        registerBox.setAlignment(Pos.CENTER);

        Label noAccountLabel = new Label("Don't have an account?");
        noAccountLabel.setStyle("-fx-text-fill: gray; -fx-font-size: 12;");

        registerButton = new Button("Sign up now");
        registerButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #667eea; -fx-font-weight: bold; -fx-font-size: 12; -fx-underline: true; -fx-padding: 0;");

        registerBox.getChildren().addAll(noAccountLabel, registerButton);

        formFields.getChildren().addAll(emailBox, passwordBox, optionsBox, loginButton, registerBox);
        loginForm.getChildren().addAll(welcomeLabel, signInLabel, formFields);

        return loginForm;
    }

    // In ModernLoginView.java - Update the setupEventHandlers method
    private void setupEventHandlers() {
        if (loginButton != null) {
            loginButton.setOnAction(e -> {
                System.out.println("Login button clicked"); // Debug
                if (onLoginHandler != null) {
                    onLoginHandler.run();
                } else {
                    System.out.println("No login handler set"); // Debug
                }
            });
        }

        if (registerButton != null) {
            registerButton.setOnAction(e -> {
                System.out.println("Register button clicked"); // Debug
                if (onRegisterHandler != null) {
                    onRegisterHandler.run();
                } else {
                    System.out.println("No register handler set"); // Debug
                }
            });
        }

        if (forgotPasswordLink != null) {
            forgotPasswordLink.setOnAction(e -> {
                System.out.println("Forgot password clicked"); // Debug
                if (onForgotPasswordHandler != null) {
                    onForgotPasswordHandler.run();
                } else {
                    System.out.println("No forgot password handler set"); // Debug
                }
            });
        }
    }

    private void setupHoverEffects() {
        loginButton.setOnMouseEntered(e ->
                loginButton.setStyle("-fx-background-color: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%); " +
                        "-fx-text-fill: #5ed317; -fx-font-weight: bold; -fx-font-size: 14px; " +
                        "-fx-pref-height: 50px; -fx-pref-width: 300px; -fx-background-radius: 15;")
        );

        loginButton.setOnMouseExited(e ->
                loginButton.setStyle("-fx-background-color: linear-gradient(135deg, #667eea 0%, #764ba2 100%); " +
                        "-fx-text-fill: #5ed317; -fx-font-weight: bold; -fx-font-size: 14px; " +
                        "-fx-pref-height: 50px; -fx-pref-width: 300px; -fx-background-radius: 15;")
        );
    }

    // Getters for user input
    public String getEmail() { return emailField.getText(); }
    public String getPassword() { return passwordField.getText(); }

    // Setters for event handlers
    public void setOnLoginHandler(Runnable handler) { this.onLoginHandler = handler; }
    public void setOnRegisterHandler(Runnable handler) { this.onRegisterHandler = handler; }
    public void setOnForgotPasswordHandler(Runnable handler) { this.onForgotPasswordHandler = handler; }

    // UI methods
    public void clearFields() {
        emailField.clear();
        passwordField.clear();
    }

    public void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public BorderPane getView() { return root; }
}