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
 * RegistrationScreen - экран регистрации нового клиента
 */
public class RegistrationScreen {
    private final MainNavigationController navigationController;
    private final CinemaApiService apiService;
    private final StackPane root;

    public RegistrationScreen(MainNavigationController navigationController, CinemaApiService apiService) {
        this.navigationController = navigationController;
        this.apiService = apiService;
        this.root = new StackPane();
        initializeComponents();
    }

    private void initializeComponents() {
        VBox mainContainer = new VBox();
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.setStyle("-fx-background-color: #1a1b1e;");

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background-color: transparent;");

        VBox scrollContent = new VBox();
        scrollContent.setAlignment(Pos.CENTER);
        scrollContent.setPadding(new Insets(32));

        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(36, 48, 36, 48));
        card.setMaxWidth(420);
        card.getStyleClass().add("login-container");

        Label title = new Label("Регистрация");
        title.getStyleClass().add("login-title");

        Label subtitle = new Label("Создайте аккаунт клиента");
        subtitle.getStyleClass().add("login-subtitle");

        TextField usernameField = createField("Логин");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Пароль");
        passwordField.setMaxWidth(Double.MAX_VALUE);
        passwordField.getStyleClass().add("login-field");
        TextField fullNameField = createField("ФИО");
        TextField emailField = createField("Email");
        TextField phoneField = createField("Телефон");

        Label statusLabel = new Label();
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        statusLabel.setAlignment(Pos.CENTER);

        Button registerBtn = new Button("Создать аккаунт");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setPrefHeight(44);
        registerBtn.getStyleClass().add("login-button");
        registerBtn.setDefaultButton(true);

        Button backBtn = new Button("Уже есть аккаунт? Войти");
        backBtn.setMaxWidth(Double.MAX_VALUE);
        backBtn.setPrefHeight(36);
        backBtn.getStyleClass().add("outline-button");
        backBtn.setOnAction(e -> navigationController.showLogin());

        registerBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || email.isEmpty()) {
                statusLabel.setText("Заполните все обязательные поля");
                statusLabel.getStyleClass().removeAll("status-label", "status-label-error");
                statusLabel.getStyleClass().add("status-label-error");
                return;
            }

            registerBtn.setDisable(true);
            statusLabel.setText("Регистрация...");
            statusLabel.getStyleClass().removeAll("status-label-error");
            statusLabel.getStyleClass().add("status-label");

            new Thread(() -> {
                try {
                    User user = apiService.register(username, password, fullName, email, phone);
                    javafx.application.Platform.runLater(() ->
                            navigationController.navigateToMainWithSidebar(user));
                } catch (ApiException ex) {
                    javafx.application.Platform.runLater(() -> {
                        statusLabel.setText(ex.getMessage());
                        statusLabel.getStyleClass().removeAll("status-label");
                        statusLabel.getStyleClass().add("status-label-error");
                        registerBtn.setDisable(false);
                    });
                } catch (Exception ex) {
                    javafx.application.Platform.runLater(() -> {
                        statusLabel.setText("Ошибка подключения к серве��у");
                        statusLabel.getStyleClass().removeAll("status-label");
                        statusLabel.getStyleClass().add("status-label-error");
                        registerBtn.setDisable(false);
                    });
                }
            }).start();
        });

        VBox fields = new VBox(10);
        fields.getChildren().addAll(
                labeledField("Логин *", usernameField),
                labeledField("Пароль *", passwordField),
                labeledField("ФИО *", fullNameField),
                labeledField("Email *", emailField),
                labeledField("Телефон", phoneField));

        card.getChildren().addAll(title, subtitle, new Separator(),
                fields, registerBtn, statusLabel, backBtn);

        scrollContent.getChildren().add(card);
        scroll.setContent(scrollContent);
        mainContainer.getChildren().add(scroll);
        root.getChildren().add(mainContainer);
    }

    private TextField createField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setMaxWidth(Double.MAX_VALUE);
        field.getStyleClass().add("login-field");
        return field;
    }

    private VBox labeledField(String label, Control field) {
        VBox box = new VBox(4);
        Label l = new Label(label);
        l.setStyle("-fx-text-fill: #909399; -fx-font-size: 12px; -fx-font-weight: bold;");
        box.getChildren().addAll(l, field);
        return box;
    }

    public StackPane getRoot() {
        return root;
    }
}
