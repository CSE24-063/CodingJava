// src/main/java/com/banking/view/ModernDashboardView.java
package com.banking.view;

import com.banking.model.Account;
import com.banking.model.Transaction;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.shape.Circle;

public class Dashboard {
    private BorderPane root;
    private TableView<Account> accountsTable;
    private TableView<Transaction> transactionsTable;
    private Label welcomeLabel;
    private Label totalBalanceLabel;
    private Label totalAccountsLabel;
    private Label recentTransactionsLabel;

    // Event handlers
    private Runnable onLogoutHandler;
    private Runnable onOpenAccountHandler;
    private Runnable onDepositHandler;
    private Runnable onWithdrawHandler;
    private Runnable onTransferHandler;
    private Runnable onApplyInterestHandler;
    private Runnable onRefreshHandler;
    private Runnable onAccountSelectedHandler;
    private Runnable onProfileHandler;

    // Button references
    private Button logoutButton;
    private Button profileButton;
    private Button openAccountBtn;
    private Button depositBtn;
    private Button withdrawBtn;
    private Button transferBtn;
    private Button interestBtn;
    private Button refreshBtn;

    public Dashboard() {
        createView();
        setupEventHandlers();
    }

    private void createView() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;");

        // Header
        HBox header = createHeader();
        root.setTop(header);

        // Main content area
        StackPane mainContent = createMainContent();
        root.setCenter(mainContent);
    }

    private HBox createHeader() {
        HBox header = new HBox(20);
        header.setStyle("-fx-background-color: white; -fx-padding: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        header.setAlignment(Pos.CENTER_LEFT);

        // Bank logo and name
        HBox brandBox = new HBox(15);
        brandBox.setAlignment(Pos.CENTER_LEFT);

        Circle logoCircle = new Circle(20);
        logoCircle.setFill(Color.web("#667eea"));

        Label bankName = new Label("Banking System");
        bankName.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        bankName.setTextFill(Color.web("#2d3748"));

        brandBox.getChildren().addAll(logoCircle, bankName);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // User info and controls
        HBox userBox = new HBox(15);
        userBox.setAlignment(Pos.CENTER);

        welcomeLabel = new Label("Welcome, User");
        welcomeLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 14));
        welcomeLabel.setTextFill(Color.web("#4a5568"));

        profileButton = new Button("👤 Profile");
        profileButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #667eea; -fx-font-weight: bold; -fx-border-color: #667eea; -fx-border-radius: 15; -fx-padding: 8 16;");

        logoutButton = new Button("Logout");
        logoutButton.setStyle("-fx-background-color: #e53e3e; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 15; -fx-padding: 8 20;");

        userBox.getChildren().addAll(welcomeLabel, profileButton, logoutButton);
        header.getChildren().addAll(brandBox, spacer, userBox);

        return header;
    }

    private StackPane createMainContent() {
        StackPane mainContent = new StackPane();
        mainContent.setPadding(new Insets(20));

        // Dashboard cards at top
        VBox dashboardContent = new VBox(20);

        // Summary cards
        HBox summaryCards = createSummaryCards();

        // Main content split
        HBox contentSplit = new HBox(20);

        // Left sidebar - Quick actions
        VBox sidebar = createSidebar();

        // Right content - Accounts and Transactions
        VBox mainPanel = createMainPanel();

        contentSplit.getChildren().addAll(sidebar, mainPanel);
        HBox.setHgrow(mainPanel, Priority.ALWAYS);

        dashboardContent.getChildren().addAll(summaryCards, contentSplit);
        mainContent.getChildren().add(dashboardContent);

        return mainContent;
    }

    private HBox createSummaryCards() {
        HBox cardsContainer = new HBox(20);

        // Total Balance Card
        VBox balanceCard = createSummaryCard("Total Balance", "BWP 0.00", "#667eea", "💰");

        // Total Accounts Card
        VBox accountsCard = createSummaryCard("Total Accounts", "0", "#48bb78", "🏦");

        // Recent Transactions Card
        VBox transactionsCard = createSummaryCard("Recent Transactions", "0", "#ed8936", "📊");

        cardsContainer.getChildren().addAll(balanceCard, accountsCard, transactionsCard);
        return cardsContainer;
    }

    private VBox createSummaryCard(String title, String value, String color, String emoji) {
        VBox card = new VBox(15);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 25; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        card.setPrefWidth(250);

        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label emojiLabel = new Label(emoji);
        emojiLabel.setStyle("-fx-font-size: 24px;");

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.MEDIUM, 14));
        titleLabel.setTextFill(Color.web("#718096"));

        headerBox.getChildren().addAll(emojiLabel, titleLabel);

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        valueLabel.setTextFill(Color.web(color));

        // Store references to update later
        if (title.equals("Total Balance")) {
            totalBalanceLabel = valueLabel;
        } else if (title.equals("Total Accounts")) {
            totalAccountsLabel = valueLabel;
        } else if (title.equals("Recent Transactions")) {
            recentTransactionsLabel = valueLabel;
        }

        card.getChildren().addAll(headerBox, valueLabel);
        return card;
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(15);
        sidebar.setPrefWidth(300);
        sidebar.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 25; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        Label actionsLabel = new Label("Quick Actions");
        actionsLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        actionsLabel.setTextFill(Color.web("#2d3748"));
        actionsLabel.setPadding(new Insets(0, 0, 10, 0));

        // Create action buttons with labels
        VBox buttonsContainer = new VBox(12);

        openAccountBtn = createActionButtonWithLabel(
                "📄",
                "Open New Account",
                "Create a new savings, investment, or cheque account",
                "#667eea"
        );

        depositBtn = createActionButtonWithLabel(
                "💰",
                "Make Deposit",
                "Add funds to any of your accounts",
                "#48bb78"
        );

        withdrawBtn = createActionButtonWithLabel(
                "💸",
                "Withdraw Funds",
                "Withdraw money from your accounts",
                "#ed8936"
        );

        transferBtn = createActionButtonWithLabel(
                "🔄",
                "Transfer Money",
                "Transfer between your accounts or to others",
                "#9f7aea"
        );

        interestBtn = createActionButtonWithLabel(
                "📈",
                "Apply Interest",
                "Apply monthly interest to eligible accounts",
                "#38b2ac"
        );

        refreshBtn = createActionButtonWithLabel(
                "🔄",
                "Refresh Data",
                "Update account balances and transactions",
                "#4299e1"
        );

        buttonsContainer.getChildren().addAll(
                openAccountBtn, depositBtn, withdrawBtn,
                transferBtn, interestBtn, refreshBtn
        );

        sidebar.getChildren().addAll(actionsLabel, buttonsContainer);
        return sidebar;
    }

    private Button createActionButtonWithLabel(String emoji, String title, String description, String color) {
        Button button = new Button();
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; " +
                "-fx-pref-height: 70px; -fx-pref-width: 100%; -fx-background-radius: 12; -fx-padding: 0;");
        button.setMaxWidth(Double.MAX_VALUE);

        // Create content for the button
        HBox content = new HBox(15);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(0, 15, 0, 15));

        // Emoji/icon
        Label emojiLabel = new Label(emoji);
        emojiLabel.setStyle("-fx-font-size: 20px; -fx-padding: 0;");

        // Text content
        VBox textContainer = new VBox(2);
        textContainer.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: rgba(255,255,255,0.9); -fx-wrap-text: true;");
        descLabel.setMaxWidth(200);

        textContainer.getChildren().addAll(titleLabel, descLabel);

        content.getChildren().addAll(emojiLabel, textContainer);
        button.setGraphic(content);

        // Add hover effects
        button.setOnMouseEntered(e -> {
            button.setStyle("-fx-background-color: " + darkenColor(color) + "; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-pref-height: 70px; -fx-pref-width: 100%; -fx-background-radius: 12; -fx-padding: 0;");
            button.setEffect(new javafx.scene.effect.DropShadow(javafx.scene.effect.BlurType.GAUSSIAN,
                    Color.rgb(0, 0, 0, 0.3), 5, 0.1, 0, 2));
        });

        button.setOnMouseExited(e -> {
            button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-pref-height: 70px; -fx-pref-width: 100%; -fx-background-radius: 12; -fx-padding: 0;");
            button.setEffect(null);
        });

        button.setOnMousePressed(e -> {
            button.setStyle("-fx-background-color: " + darkenColor(color, 20) + "; -fx-text-fill: white; -fx-font-weight: bold; " +
                    "-fx-pref-height: 70px; -fx-pref-width: 100%; -fx-background-radius: 12; -fx-padding: 0;");
        });

        return button;
    }

    private String darkenColor(String color) {
        return darkenColor(color, 10);
    }

    private String darkenColor(String color, int percent) {
        // Simple color darkening for hover effect
        switch (color) {
            case "#667eea": return percent > 10 ? "#4c51bf" : "#5a67d8";
            case "#48bb78": return percent > 10 ? "#2f855a" : "#38a169";
            case "#ed8936": return percent > 10 ? "#c05621" : "#dd6b20";
            case "#9f7aea": return percent > 10 ? "#6b46c1" : "#805ad5";
            case "#38b2ac": return percent > 10 ? "#2c7a7b" : "#319795";
            case "#4299e1": return percent > 10 ? "#2b6cb0" : "#3182ce";
            default: return color;
        }
    }

    private VBox createMainPanel() {
        VBox mainPanel = new VBox(20);

        // Accounts Section
        VBox accountsSection = createAccountsSection();

        // Transactions Section
        VBox transactionsSection = createTransactionsSection();

        mainPanel.getChildren().addAll(accountsSection, transactionsSection);
        VBox.setVgrow(accountsSection, Priority.ALWAYS);
        VBox.setVgrow(transactionsSection, Priority.ALWAYS);

        return mainPanel;
    }

    private VBox createAccountsSection() {
        VBox accountsSection = new VBox(15);
        accountsSection.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 25; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        HBox headerBox = new HBox();
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("My Accounts");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        title.setTextFill(Color.web("#2d3748"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label accountCountLabel = new Label("0 accounts");
        accountCountLabel.setStyle("-fx-text-fill: #718096; -fx-font-size: 14;");

        headerBox.getChildren().addAll(title, spacer, accountCountLabel);

        accountsTable = new TableView<>();
        setupAccountsTable();
        accountsTable.setPrefHeight(200);

        accountsSection.getChildren().addAll(headerBox, accountsTable);
        VBox.setVgrow(accountsTable, Priority.ALWAYS);

        return accountsSection;
    }

    private VBox createTransactionsSection() {
        VBox transactionsSection = new VBox(15);
        transactionsSection.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 25; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);");

        HBox headerBox = new HBox();
        headerBox.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("Recent Transactions");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
        title.setTextFill(Color.web("#2d3748"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label transactionCountLabel = new Label("Last 50 transactions");
        transactionCountLabel.setStyle("-fx-text-fill: #718096; -fx-font-size: 14;");

        headerBox.getChildren().addAll(title, spacer, transactionCountLabel);

        transactionsTable = new TableView<>();
        setupTransactionsTable();
        transactionsTable.setPrefHeight(200);

        transactionsSection.getChildren().addAll(headerBox, transactionsTable);
        VBox.setVgrow(transactionsTable, Priority.ALWAYS);

        return transactionsSection;
    }

    private void setupAccountsTable() {
        accountsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        accountsTable.setStyle("-fx-background-radius: 10; -fx-border-radius: 10;");
        accountsTable.setPlaceholder(new Label("No accounts found. Click 'Open New Account' to get started!"));

        // Create table columns
        TableColumn<Account, String> accNumCol = new TableColumn<>("Account Number");
        accNumCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAccountNumber()));
        accNumCol.setPrefWidth(150);

        TableColumn<Account, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAccountType()));
        typeCol.setPrefWidth(100);

        TableColumn<Account, String> balanceCol = new TableColumn<>("Balance");
        balanceCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFormattedBalance()));
        balanceCol.setPrefWidth(120);

        TableColumn<Account, String> interestCol = new TableColumn<>("Interest Rate");
        interestCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                String.format("%.4f", cellData.getValue().getInterestRate())));
        interestCol.setPrefWidth(100);

        TableColumn<Account, String> branchCol = new TableColumn<>("Branch");
        branchCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getBranch()));
        branchCol.setPrefWidth(120);

        accountsTable.getColumns().addAll(accNumCol, typeCol, balanceCol, interestCol, branchCol);
    }

    private void setupTransactionsTable() {
        transactionsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        transactionsTable.setStyle("-fx-background-radius: 10; -fx-border-radius: 10;");
        transactionsTable.setPlaceholder(new Label("No transactions yet. Make a deposit or transfer to see activity!"));

        // Create table columns
        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date & Time");
        dateCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getTransactionDate().toString()));
        dateCol.setPrefWidth(180);

        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getType()));
        typeCol.setPrefWidth(100);

        TableColumn<Transaction, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getFormattedAmount()));
        amountCol.setPrefWidth(120);

        TableColumn<Transaction, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDescription()));
        descCol.setPrefWidth(200);

        TableColumn<Transaction, String> balanceCol = new TableColumn<>("Balance After");
        balanceCol.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getFormattedBalanceAfter()));
        balanceCol.setPrefWidth(120);

        transactionsTable.getColumns().addAll(dateCol, typeCol, amountCol, descCol, balanceCol);
    }

    private void setupEventHandlers() {
        // Connect buttons to their event handlers
        if (logoutButton != null) {
            logoutButton.setOnAction(e -> {
                System.out.println("Logout button clicked");
                if (onLogoutHandler != null) onLogoutHandler.run();
            });
        }

        if (profileButton != null) {
            profileButton.setOnAction(e -> {
                System.out.println("Profile button clicked");
                if (onProfileHandler != null) onProfileHandler.run();
            });
        }

        if (openAccountBtn != null) {
            openAccountBtn.setOnAction(e -> {
                System.out.println("Open Account button clicked");
                if (onOpenAccountHandler != null) onOpenAccountHandler.run();
            });
        }

        if (depositBtn != null) {
            depositBtn.setOnAction(e -> {
                System.out.println("Deposit button clicked");
                if (onDepositHandler != null) onDepositHandler.run();
            });
        }

        if (withdrawBtn != null) {
            withdrawBtn.setOnAction(e -> {
                System.out.println("Withdraw button clicked");
                if (onWithdrawHandler != null) onWithdrawHandler.run();
            });
        }

        if (transferBtn != null) {
            transferBtn.setOnAction(e -> {
                System.out.println("Transfer button clicked");
                if (onTransferHandler != null) onTransferHandler.run();
            });
        }

        if (interestBtn != null) {
            interestBtn.setOnAction(e -> {
                System.out.println("Apply Interest button clicked");
                if (onApplyInterestHandler != null) onApplyInterestHandler.run();
            });
        }

        if (refreshBtn != null) {
            refreshBtn.setOnAction(e -> {
                System.out.println("Refresh button clicked");
                if (onRefreshHandler != null) onRefreshHandler.run();
            });
        }

        // Account selection handler
        if (accountsTable != null) {
            accountsTable.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldSelection, newSelection) -> {
                        if (newSelection != null && onAccountSelectedHandler != null) {
                            System.out.println("Account selected: " + newSelection.getAccountNumber());
                            onAccountSelectedHandler.run();
                        }
                    });
        }
    }

    // Getters and setters
    public void setWelcomeMessage(String message) {
        if (welcomeLabel != null) {
            welcomeLabel.setText(message);
        }
    }

    public void setTotalBalance(String balance) {
        if (totalBalanceLabel != null) {
            totalBalanceLabel.setText(balance);
        }
    }

    public void setTotalAccounts(String count) {
        if (totalAccountsLabel != null) {
            totalAccountsLabel.setText(count);
        }
    }

    public void setRecentTransactions(String count) {
        if (recentTransactionsLabel != null) {
            recentTransactionsLabel.setText(count);
        }
    }

    public void setAccountsData(ObservableList<Account> accounts) {
        if (accountsTable != null) {
            accountsTable.setItems(accounts);
            if (totalAccountsLabel != null) {
                totalAccountsLabel.setText(String.valueOf(accounts.size()));
            }
        }
    }

    public void setTransactionsData(ObservableList<Transaction> transactions) {
        if (transactionsTable != null) {
            transactionsTable.setItems(transactions);
            if (recentTransactionsLabel != null) {
                recentTransactionsLabel.setText(String.valueOf(transactions.size()));
            }
        }
    }

    public Account getSelectedAccount() {
        return accountsTable != null ? accountsTable.getSelectionModel().getSelectedItem() : null;
    }

    // Event handler setters
    public void setOnLogoutHandler(Runnable handler) {
        this.onLogoutHandler = handler;
        setupEventHandlers();
    }

    public void setOnOpenAccountHandler(Runnable handler) {
        this.onOpenAccountHandler = handler;
        setupEventHandlers();
    }

    public void setOnDepositHandler(Runnable handler) {
        this.onDepositHandler = handler;
        setupEventHandlers();
    }

    public void setOnWithdrawHandler(Runnable handler) {
        this.onWithdrawHandler = handler;
        setupEventHandlers();
    }

    public void setOnTransferHandler(Runnable handler) {
        this.onTransferHandler = handler;
        setupEventHandlers();
    }

    public void setOnApplyInterestHandler(Runnable handler) {
        this.onApplyInterestHandler = handler;
        setupEventHandlers();
    }

    public void setOnRefreshHandler(Runnable handler) {
        this.onRefreshHandler = handler;
        setupEventHandlers();
    }

    public void setOnAccountSelectedHandler(Runnable handler) {
        this.onAccountSelectedHandler = handler;
        setupEventHandlers();
    }

    public void setOnProfileHandler(Runnable handler) {
        this.onProfileHandler = handler;
        setupEventHandlers();
    }

    public void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public BorderPane getView() { return root; }
}