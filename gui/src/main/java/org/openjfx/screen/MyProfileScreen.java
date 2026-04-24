package org.openjfx.screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.openjfx.controller.MainNavigationController;
import org.openjfx.model.User;

/**
 * Экран профиля текущего пользователя
 */
public class MyProfileScreen {
    private final MainNavigationController navigationController;
    private final User currentUser;
    private final VBox root;

    public MyProfileScreen(MainNavigationController navigationController, User currentUser) {
        this.navigationController = navigationController;
        this.currentUser = currentUser;
        this.root = new VBox();
        initializeComponents();
    }

    private void initializeComponents() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(24));
        content.setAlignment(Pos.TOP_CENTER);

        Label titleLabel = new Label("Мой профиль");
        titleLabel.getStyleClass().add("page-title");

        VBox profileCard = createProfileCard();

        content.getChildren().addAll(titleLabel, profileCard);
        root.getChildren().add(content);
    }

    private VBox createProfileCard() {
        VBox card = new VBox(20);
        card.setPadding(new Insets(32));
        card.setMaxWidth(500);
        card.setAlignment(Pos.TOP_CENTER);
        card.setStyle(
                "-fx-background-color: #25262b;" +
                "-fx-border-color: #373a40;" +
                "-fx-border-width: 1;" +
                "-fx-background-radius: 12;" +
                "-fx-border-radius: 12;");

        // Имя пользователя
        Label nameLabel = new Label(currentUser.getFullName());
        nameLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #e1e3e8;");
        nameLabel.setAlignment(Pos.CENTER);

        // Роль
        Label roleLabel = new Label(getRoleDisplayName());
        String badgeClass = switch (currentUser.getRole() != null ? currentUser.getRole().toString() : "") {
            case "ADMIN" -> "badge-danger";
            case "CASHIER" -> "badge-success";
            case "CLIENT" -> "badge-info";
            default -> "badge-info";
        };
        roleLabel.getStyleClass().add(badgeClass);

        // Разделитель
        Separator separator = new Separator();
        separator.setMaxWidth(400);
        separator.setStyle("-fx-background-color: #373a40;");

        // Информация
        VBox infoBox = new VBox(12);
        infoBox.setAlignment(Pos.CENTER_LEFT);
        infoBox.setMaxWidth(400);

        addInfoRow(infoBox, "Логин", currentUser.getUsername());
        addInfoRow(infoBox, "Email", currentUser.getEmail() != null ? currentUser.getEmail() : "Не указан");
        addInfoRow(infoBox, "Телефон", currentUser.getPhone() != null ? currentUser.getPhone() : "Не указан");

        card.getChildren().addAll(nameLabel, roleLabel, separator, infoBox);
        return card;
    }

    private void addInfoRow(VBox container, String label, String value) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 12, 8, 12));
        row.setStyle("-fx-background-color: #1a1b1e; -fx-background-radius: 6;");

        Label keyLabel = new Label(label);
        keyLabel.setStyle("-fx-text-fill: #909399; -fx-font-size: 13px;");
        keyLabel.setMinWidth(80);

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-text-fill: #e1e3e8; -fx-font-size: 14px;");
        valueLabel.setWrapText(true);

        row.getChildren().addAll(keyLabel, valueLabel);
        container.getChildren().add(row);
    }

    private String getRoleDisplayName() {
        if (currentUser.getRole() == null) return "Пользователь";
        return switch (currentUser.getRole()) {
            case ADMIN -> "Администратор";
            case CLIENT -> "Клиент";
            case CASHIER -> "Кассир";
        };
    }

    public Parent getRoot() {
        return root;
    }
}
