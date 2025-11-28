// src/main/java/com/banking/ModernBankingApp.java
package com.banking;

import com.banking.controller.BankingController;
import com.banking.controller.UIController;
import javafx.application.Application;
import javafx.stage.Stage;

public class BankingApp extends Application {
    private BankingController bankingController;
    private UIController uiController;

    @Override
    public void start(Stage primaryStage) {
        bankingController = new BankingController();
        uiController = new UIController(primaryStage, bankingController);

        primaryStage.setTitle("Banking System - Secure & Reliable");
        primaryStage.setMinWidth(1200);
        primaryStage.setMinHeight(800);
        primaryStage.setMaximized(true);

        uiController.showInitialView();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}