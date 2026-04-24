package org.openjfx.screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.openjfx.api.CinemaApiService;
import org.openjfx.api.exception.ApiException;
import org.openjfx.controller.MainNavigationController;
import org.openjfx.model.User;

/**
 * LoginScreen - экран авторизации
 */
public class LoginScreen {
    private final MainNavigationController navigationController;
    private final CinemaApiService apiService;
    private final StackPane root;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final Button loginButton;
    private final Label statusLabel;

    public LoginScreen(MainNavigationController navigationController, CinemaApiService apiService) {
        this.navigationController = navigationController;
        this.apiService = apiService;
        this.root = new StackPane();
        this.usernameField = new TextField();
        this.passwordField = new PasswordField();
        this.loginButton = new Button("Войти");
        this.statusLabel = new Label();

        initializeComponents();
    }

    private void initializeComponents() {
        VBox mainContainer = new VBox();
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setStyle("-fx-background-color: #1a1b1e;");

        // Карточка
        VBox loginCard = new VBox(20);
        loginCard.setAlignment(Pos.CENTER);
        loginCard.setPadding(new Insets(40, 48, 40, 48));
        loginCard.setMaxWidth(420);
        loginCard.getStyleClass().add("login-container");

        // Заголовок
        Label titleLabel = new Label("Cinema");
        titleLabel.getStyleClass().add("login-title");

        Label subtitleLabel = new Label("Система управления кинотеатром");
        subtitleLabel.getStyleClass().add("login-subtitle");

        VBox headerBox = new VBox(6);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.getChildren().addAll(titleLabel, subtitleLabel);

        // Поля
        VBox fieldsBox = new VBox(12);

        VBox usernameBox = new VBox(6);
        Label usernameLabel = new Label("Логин");
        usernameLabel.setStyle("-fx-text-fill: #909399; -fx-font-size: 12px; -fx-font-weight: bold;");
        usernameField.setPromptText("Введите логин");
        usernameField.setMaxWidth(Double.MAX_VALUE);
        usernameField.getStyleClass().add("login-field");
        usernameBox.getChildren().addAll(usernameLabel, usernameField);

        VBox passwordBox = new VBox(6);
        Label passwordLabel = new Label("Пароль");
        passwordLabel.setStyle("-fx-text-fill: #909399; -fx-font-size: 12px; -fx-font-weight: bold;");
        passwordField.setPromptText("Введите пароль");
        passwordField.setMaxWidth(Double.MAX_VALUE);
        passwordField.getStyleClass().add("login-field");
        passwordBox.getChildren().addAll(passwordLabel, passwordField);

        fieldsBox.getChildren().addAll(usernameBox, passwordBox);

        // Кнопки
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(44);
        loginButton.getStyleClass().add("login-button");
        loginButton.setDefaultButton(true);

        Button registerButton = new Button("Создать аккаунт");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setPrefHeight(40);
        registerButton.getStyleClass().add("outline-button");
        registerButton.setOnAction(e -> navigationController.showRegistration());

        // Статус
        statusLabel.getStyleClass().add("status-label");
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        statusLabel.setAlignment(Pos.CENTER);

        // Тестовые аккаунты
        VBox infoBox = new VBox(6);
        infoBox.getStyleClass().add("info-box");

        Label infoTitle = new Label("Тестовые аккаунты");
        infoTitle.setStyle("-fx-text-fill: #7986cb; -fx-font-size: 12px; -fx-font-weight: bold;");

        Label adminInfo = new Label("Администратор:  admin / AdminPass!");
        adminInfo.setStyle("-fx-text-fill: #6b6e75; -fx-font-size: 11px;");

        Label cashierInfo = new Label("Кассир:  cashier / CashierPass!");
        cashierInfo.setStyle("-fx-text-fill: #6b6e75; -fx-font-size: 11px;");

        Label clientInfo = new Label("Клиент:  client / ClientPass!");
        clientInfo.setStyle("-fx-text-fill: #6b6e75; -fx-font-size: 11px;");

        infoBox.getChildren().addAll(infoTitle, adminInfo, cashierInfo, clientInfo);

        // Сборка
        loginCard.getChildren().addAll(
                headerBox,
                new Separator(),
                fieldsBox,
                loginButton,
                registerButton,
                statusLabel,
                infoBox);

        mainContainer.getChildren().add(loginCard);
        root.getChildren().add(mainContainer);

        setupEventHandlers();
    }

    private void setupEventHandlers() {
        loginButton.setOnAction(e -> handleLogin());
        usernameField.setOnAction(e -> passwordField.requestFocus());
        passwordField.setOnAction(e -> handleLogin());
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showStatus("Заполните все поля", "status-label-error");
            return;
        }

        showStatus("Вход в систему...", "status-label");
        loginButton.setDisable(true);

        new Thread(() -> {
            try {
                User user = apiService.login(username, password);
                javafx.application.Platform.runLater(() -> {
                    showStatus("Вход выполнен", "status-label-success");
                    navigationController.navigateToMainWithSidebar(user);
                });
            } catch (ApiException ex) {
                javafx.application.Platform.runLater(() -> {
                    showStatus(ex.getMessage(), "status-label-error");
                    loginButton.setDisable(false);
                });
            } catch (Exception ex) {
                javafx.application.Platform.runLater(() -> {
                    showStatus("Ошибка подключения к серверу", "status-label-error");
                    loginButton.setDisable(false);
                });
            }
        }).start();
    }

    private void showStatus(String text, String styleClass) {
        statusLabel.setText(text);
        statusLabel.getStyleClass().removeAll("status-label", "status-label-error", "status-label-success");
        statusLabel.getStyleClass().add(styleClass);
    }

    public StackPane getRoot() {
        return root;
    }
}
