package org.openjfx.screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.*;
import org.openjfx.api.CinemaApiService;

import java.util.List;
import java.util.Map;

/**
 * ClientStatsScreen - персональная статистика клиента
 */
public class ClientStatsScreen {
    private final CinemaApiService apiService;
    private final VBox root;

    public ClientStatsScreen(CinemaApiService apiService) {
        this.apiService = apiService;
        this.root = new VBox(20);
        root.setPadding(new Insets(24));
        loadStats();
    }

    private void loadStats() {
        ProgressIndicator loading = new ProgressIndicator();
        loading.setMaxSize(32, 32);
        VBox loadBox = new VBox(loading);
        loadBox.setAlignment(Pos.CENTER);
        loadBox.setPadding(new Insets(32));
        root.getChildren().add(loadBox);

        new Thread(() -> {
            try {
                Map<String, Object> stats = apiService.getClientStats();
                javafx.application.Platform.runLater(() -> {
                    root.getChildren().clear();
                    buildUI(stats);
                });
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    root.getChildren().clear();
                    Label err = new Label("Ошибка загрузки: " + e.getMessage());
                    err.setStyle("-fx-text-fill: #ef5350;");
                    root.getChildren().add(err);
                });
            }
        }).start();
    }

    @SuppressWarnings("unchecked")
    private void buildUI(Map<String, Object> stats) {
        Label title = new Label("Моя статистика");
        title.getStyleClass().add("page-title");

        HBox cards = new HBox(12);
        cards.getChildren().addAll(
                createMetricCard("Всего билетов", String.valueOf(stats.getOrDefault("totalTickets", 0)), "#5c6bc0"),
                createMetricCard("Активных", String.valueOf(stats.getOrDefault("activeTickets", 0)), "#4caf50"),
                createMetricCard("Потрачено", stats.getOrDefault("totalSpent", 0) + " ₽", "#ffa726")
        );

        root.getChildren().addAll(title, cards);

        // Любимые фильмы
        Object favObj = stats.get("favoriteMovies");
        if (favObj instanceof List<?> favorites && !favorites.isEmpty()) {
            VBox favBox = createSection("Любимые фильмы");
            for (Object item : favorites) {
                if (item instanceof Map<?, ?>) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> m = (Map<String, Object>) item;
                    String movieTitle = String.valueOf(m.getOrDefault("title", "—"));
                    String visits = String.valueOf(m.getOrDefault("visits", 0));

                    HBox row = new HBox(12);
                    row.setAlignment(Pos.CENTER_LEFT);
                    row.setPadding(new Insets(4, 0, 4, 0));

                    Label titleLabel = new Label(movieTitle);
                    titleLabel.setStyle("-fx-text-fill: #e1e3e8; -fx-font-size: 13px;");
                    HBox.setHgrow(titleLabel, Priority.ALWAYS);

                    Label visitsLabel = new Label(visits + " посещ.");
                    visitsLabel.setStyle("-fx-text-fill: #909399; -fx-font-size: 12px;");

                    row.getChildren().addAll(titleLabel, visitsLabel);
                    favBox.getChildren().add(row);
                }
            }
            root.getChildren().add(favBox);
        }

        // Посещения по месяцам
        Object monthsObj = stats.get("visitsByMonth");
        if (monthsObj instanceof Map<?, ?> months && !months.isEmpty()) {
            VBox monthsBox = createSection("Посещения по месяцам");
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) months).entrySet()) {
                HBox row = new HBox(12);
                row.setAlignment(Pos.CENTER_LEFT);

                Label month = new Label(String.valueOf(entry.getKey()));
                month.setStyle("-fx-text-fill: #909399; -fx-font-size: 12px;");
                month.setMinWidth(90);

                int count = ((Number) entry.getValue()).intValue();
                HBox bar = new HBox();
                bar.setMinHeight(16);
                bar.setMinWidth(Math.max(count * 30, 4));
                bar.setMaxWidth(Math.max(count * 30, 4));
                bar.setStyle("-fx-background-color: #5c6bc0; -fx-background-radius: 4;");

                Label countLabel = new Label(String.valueOf(count));
                countLabel.setStyle("-fx-text-fill: #e1e3e8; -fx-font-size: 12px;");

                row.getChildren().addAll(month, bar, countLabel);
                monthsBox.getChildren().add(row);
            }
            root.getChildren().add(monthsBox);
        }
    }

    private VBox createMetricCard(String label, String value, String color) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(24));
        card.setAlignment(Pos.CENTER);
        card.setMinWidth(150);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setStyle(
            "-fx-background-color: #25262b; -fx-background-radius: 12;" +
            "-fx-border-color: #373a40; -fx-border-width: 1; -fx-border-radius: 12;");

        Label valLabel = new Label(value);
        valLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        Label nameLabel = new Label(label);
        nameLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #909399;");

        card.getChildren().addAll(valLabel, nameLabel);
        return card;
    }

    private VBox createSection(String title) {
        VBox section = new VBox(10);
        section.setPadding(new Insets(16));
        section.setStyle(
            "-fx-background-color: #25262b; -fx-background-radius: 12;" +
            "-fx-border-color: #373a40; -fx-border-width: 1; -fx-border-radius: 12;");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("section-title");
        section.getChildren().add(titleLabel);
        return section;
    }

    public VBox getRoot() {
        return root;
    }
}
