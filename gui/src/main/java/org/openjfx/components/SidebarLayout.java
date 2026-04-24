package org.openjfx.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Переиспользуемый компонент Sidebar Layout
 *
 * Предоставляет единый интерфейс с боковой панелью навигации
 * и областью контента справа
 */
public class SidebarLayout extends BorderPane {

    private final VBox sidebar;
    private final StackPane contentArea;
    private final Label userInfoLabel;
    private final VBox menuContainer;
    private final Map<String, Button> menuButtons = new HashMap<>();

    private static final double SIDEBAR_WIDTH = 240;

    public SidebarLayout(String userName, String userRole) {
        this.getStyleClass().add("sidebar-layout");

        // === SIDEBAR ===
        sidebar = new VBox(4);
        sidebar.setPrefWidth(SIDEBAR_WIDTH);
        sidebar.setMinWidth(SIDEBAR_WIDTH);
        sidebar.setMaxWidth(SIDEBAR_WIDTH);
        sidebar.setPadding(new Insets(20, 12, 20, 12));
        sidebar.getStyleClass().add("sidebar");

        // Бренд
        Label appTitle = new Label("Cinema");
        appTitle.getStyleClass().add("sidebar-brand");

        // Информация о пользователе
        userInfoLabel = new Label(userName + "\n" + userRole);
        userInfoLabel.getStyleClass().add("sidebar-user");
        userInfoLabel.setWrapText(true);
        userInfoLabel.setMaxWidth(SIDEBAR_WIDTH - 24);

        // Разделитель
        Region separator = new Region();
        separator.setPrefHeight(1);
        separator.setMaxWidth(Double.MAX_VALUE);
        separator.setStyle("-fx-background-color: #2c2e33;");

        // Контейнер для меню
        menuContainer = new VBox(2);
        menuContainer.setPadding(new Insets(12, 0, 0, 0));

        ScrollPane menuScroll = new ScrollPane(menuContainer);
        menuScroll.setFitToWidth(true);
        menuScroll.setStyle("-fx-background-color: transparent;");
        menuScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(menuScroll, Priority.ALWAYS);

        sidebar.getChildren().addAll(appTitle, userInfoLabel, separator, menuScroll);

        // === CONTENT AREA ===
        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: #1a1b1e;");
        contentArea.setPadding(new Insets(0));

        this.setLeft(sidebar);
        this.setCenter(contentArea);
    }

    /**
     * Добавить пункт меню в sidebar
     */
    public Button addMenuItem(String id, String text, String icon) {
        Button menuItem = new Button(icon + "  " + text);
        menuItem.setMaxWidth(Double.MAX_VALUE);
        menuItem.setAlignment(Pos.CENTER_LEFT);
        menuItem.getStyleClass().addAll("sidebar-menu-item");
        menuItem.setMnemonicParsing(false);

        menuButtons.put(id, menuItem);
        menuContainer.getChildren().add(menuItem);
        return menuItem;
    }

    /**
     * Добавить разделитель в меню
     */
    public void addMenuSeparator() {
        Region separator = new Region();
        separator.setPrefHeight(1);
        separator.setMaxWidth(Double.MAX_VALUE);
        separator.setStyle("-fx-background-color: #2c2e33;");
        VBox.setMargin(separator, new Insets(8, 4, 8, 4));
        menuContainer.getChildren().add(separator);
    }

    /**
     * Установить активный пункт меню
     */
    public void setActiveMenuItem(String id) {
        menuButtons.values().forEach(btn -> btn.getStyleClass().remove("active"));

        Button activeBtn = menuButtons.get(id);
        if (activeBtn != null) {
            activeBtn.getStyleClass().add("active");
        }
    }

    /**
     * Установить контент в правую область
     */
    public void setContent(Node content) {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(content);
    }

    /**
     * Получить кнопку меню по ID
     */
    public Button getMenuItem(String id) {
        return menuButtons.get(id);
    }

    /**
     * Обновить информацию о пользователе
     */
    public void setUserInfo(String userName, String userRole) {
        userInfoLabel.setText(userName + "\n" + userRole);
    }
}
