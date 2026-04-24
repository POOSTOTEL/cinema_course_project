package org.openjfx.screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.openjfx.api.CinemaApiService;
import org.openjfx.controller.MainNavigationController;
import org.openjfx.model.User;
import org.openjfx.util.ButtonStyles;

/**
 * MainScreen - главное меню после авторизации
 * 
 * Показывает кнопки навигации в зависимости от роли пользователя:
 * - ADMIN: управление пользователями, фильмами, залами, сеансами
 * - CASHIER: продажа билетов
 * - MANAGER: управление сеансами, фильмами
 */
public class MainScreen {
    private final MainNavigationController navigationController;
    private final CinemaApiService apiService;
    private final User currentUser;
    private final BorderPane root;

    public MainScreen(MainNavigationController navigationController, CinemaApiService apiService,
            User currentUser) {
        this.navigationController = navigationController;
        this.apiService = apiService;
        this.currentUser = currentUser;
        this.root = new BorderPane();

        initializeComponents();
        setupLayout();
    }

    private void initializeComponents() {
        // Верхняя панель с информацией о пользователе
        HBox topBar = createTopBar();
        root.setTop(topBar);

        // Центральная область с кнопками навигации
        VBox centerContent = createCenterContent();
        root.setCenter(centerContent);
    }

    private HBox createTopBar() {
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: #1e1f22; -fx-text-fill: white;");
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label welcomeLabel = new Label("Добро пожаловать, " + currentUser.getFullName());
        welcomeLabel.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 16px; -fx-font-weight: bold;");

        Label roleLabel = new Label("Роль: " + getRoleDisplayName());
        roleLabel.setStyle("-fx-text-fill: #b5bac1; -fx-font-size: 14px;");

        // Кнопка выхода - обычная кнопка (не опасная)
        Button logoutButton = new Button("Выйти");
        ButtonStyles.applyNeutralStyle(logoutButton);
        logoutButton.setOnAction(e -> {
            apiService.logout();
            navigationController.showLogin();
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        VBox userInfo = new VBox(2);
        userInfo.getChildren().addAll(welcomeLabel, roleLabel);

        topBar.getChildren().addAll(userInfo, spacer, logoutButton);

        return topBar;
    }

    private VBox createCenterContent() {
        VBox centerContent = new VBox(20);
        centerContent.setAlignment(Pos.CENTER);
        centerContent.setPadding(new Insets(30));

        Label titleLabel = new Label("Выберите действие:");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        titleLabel.setStyle("-fx-text-fill: #ffffff;");

        // Создаем кнопки в зависимости от роли
        VBox buttonsBox = new VBox(15);
        buttonsBox.setAlignment(Pos.CENTER);
        buttonsBox.setMaxWidth(400);

        // Функции в зависимости от роли
        switch (currentUser.getRole()) {
            case ADMIN:
                addAdminButtons(buttonsBox);
                break;
            case CASHIER:
                addCashierButtons(buttonsBox);
                break;
            case CLIENT:
                addClientButtons(buttonsBox);
                break;
        }

        centerContent.getChildren().addAll(titleLabel, buttonsBox);

        return centerContent;
    }

    private void addAdminButtons(VBox buttonsBox) {
        // Управление сеансами
        Button sessionsButton = createNavigationButton("📋 Управление сеансами",
                "Просмотр и управление расписанием сеансов");
        sessionsButton.setOnAction(e -> navigationController.showSessionsManagement());

        // Управление фильмами
        Button moviesButton = createNavigationButton("🎬 Управление фильмами",
                "Добавление, редактирование и удаление фильмов");
        moviesButton.setOnAction(e -> navigationController.showMoviesManagement());

        // Управление пользователями системы
        Button usersButton = createNavigationButton("🔐 Управление пользователями",
                "Создание и редактирование учетных записей");
        usersButton.setOnAction(e -> navigationController.showUsersManagement());

        buttonsBox.getChildren().addAll(sessionsButton, moviesButton, usersButton);
    }

    private void addCashierButtons(VBox buttonsBox) {
        // Продажа билетов
        Button ticketSalesButton = createNavigationButton("🎟️ Продажа билетов",
                "Продажа и бронирование билетов на сеансы");
        ticketSalesButton.setOnAction(e -> navigationController.showTicketSales());

        // Управление билетами
        Button ticketsButton = createNavigationButton("📋 Управление билетами",
                "Просмотр и управление статусами билетов");
        ticketsButton.setOnAction(e -> navigationController.showTicketsManagement());

        buttonsBox.getChildren().addAll(ticketSalesButton, ticketsButton);
    }

    private void addClientButtons(VBox buttonsBox) {
        Button afishaButton = createNavigationButton("🎬 Афиша",
                "Просмотр расписания и бронирование билетов");
        afishaButton.setOnAction(e -> navigationController.showMainScreen(currentUser));

        buttonsBox.getChildren().add(afishaButton);
    }

    private Button createNavigationButton(String title, String description) {
        Button button = new Button();
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(80);

        // Создаем кастомное содержимое кнопки
        VBox content = new VBox(5);
        content.setAlignment(Pos.CENTER_LEFT);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        titleLabel.setStyle("-fx-text-fill: #ffffff;");

        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        descLabel.setStyle("-fx-text-fill: #b5bac1;");

        content.getChildren().addAll(titleLabel, descLabel);
        button.setGraphic(content);

        // Стиль кнопки для темной темы
        button.setStyle(
                "-fx-background-color: #1e1f22; " +
                        "-fx-border-color: #3f4147; " +
                        "-fx-border-width: 1; " +
                        "-fx-background-radius: 5; " +
                        "-fx-border-radius: 5;");

        // Эффект при наведении с красным акцентом
        button.setOnMouseEntered(e -> button.setStyle(
                "-fx-background-color: #2b2d31; " +
                        "-fx-border-color: #ee2d37; " +
                        "-fx-border-width: 2; " +
                        "-fx-background-radius: 5; " +
                        "-fx-border-radius: 5;"));

        button.setOnMouseExited(e -> button.setStyle(
                "-fx-background-color: #1e1f22; " +
                        "-fx-border-color: #3f4147; " +
                        "-fx-border-width: 1; " +
                        "-fx-background-radius: 5; " +
                        "-fx-border-radius: 5;"));

        return button;
    }

    private String getRoleDisplayName() {
        switch (currentUser.getRole()) {
            case ADMIN:
                return "Администратор";
            case CASHIER:
                return "Кассир";
            case CLIENT:
                return "Клиент";
            default:
                return currentUser.getRole().toString();
        }
    }

    private void setupLayout() {
        root.setStyle("-fx-background-color: #2b2d31;");
    }

    public BorderPane getRoot() {
        return root;
    }
}
