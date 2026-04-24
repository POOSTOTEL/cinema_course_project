package org.openjfx.screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.openjfx.components.SidebarLayout;
import org.openjfx.dto.UserDto;

/**
 * Базовый абстрактный класс для всех экранов с sidebar
 */
public abstract class BaseScreen {

    protected SidebarLayout layout;
    protected UserDto currentUser;

    public BaseScreen(UserDto currentUser) {
        this.currentUser = currentUser;
        this.layout = new SidebarLayout(
            currentUser.getFullName(),
            getRoleDisplayName(currentUser.getRole().toString())
        );

        initializeMenu();
        loadDefaultContent();
    }

    protected abstract void initializeMenu();
    protected abstract void loadDefaultContent();

    public Parent getRoot() {
        return layout;
    }

    protected void setContent(Node content) {
        layout.setContent(content);
    }

    protected VBox createPageHeader(String title, String subtitle) {
        VBox header = new VBox(4);
        header.setPadding(new Insets(0, 0, 20, 0));

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("page-title");

        if (subtitle != null && !subtitle.isEmpty()) {
            Label subtitleLabel = new Label(subtitle);
            subtitleLabel.getStyleClass().add("page-subtitle");
            header.getChildren().addAll(titleLabel, subtitleLabel);
        } else {
            header.getChildren().add(titleLabel);
        }

        return header;
    }

    protected VBox createContentContainer() {
        VBox container = new VBox(16);
        container.setAlignment(Pos.TOP_LEFT);
        container.setPadding(new Insets(24));
        VBox.setVgrow(container, Priority.ALWAYS);
        return container;
    }

    protected void showError(String message) {
        VBox errorBox = new VBox(12);
        errorBox.setAlignment(Pos.CENTER);
        errorBox.setPadding(new Insets(48));

        Label errorLabel = new Label("Ошибка");
        errorLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #ef5350;");

        Label messageLabel = new Label(message);
        messageLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #909399;");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(500);

        errorBox.getChildren().addAll(errorLabel, messageLabel);
        setContent(errorBox);
    }

    protected void showLoading(String message) {
        VBox loadingBox = new VBox(16);
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.setPadding(new Insets(48));

        ProgressIndicator indicator = new ProgressIndicator();
        indicator.setMaxSize(32, 32);

        Label loadingLabel = new Label(message);
        loadingLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #909399;");

        loadingBox.getChildren().addAll(indicator, loadingLabel);
        setContent(loadingBox);
    }

    private String getRoleDisplayName(String role) {
        return switch (role.toUpperCase()) {
            case "ADMIN" -> "Администратор";
            case "CASHIER" -> "Кассир";
            case "CLIENT" -> "Клиент";
            default -> role;
        };
    }

    protected boolean hasRole(String role) {
        return currentUser.getRole().toString().equalsIgnoreCase(role);
    }

    protected boolean hasAnyRole(String... roles) {
        String userRole = currentUser.getRole().toString();
        for (String role : roles) {
            if (userRole.equalsIgnoreCase(role)) {
                return true;
            }
        }
        return false;
    }
}
