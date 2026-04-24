package org.openjfx.screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.*;
import org.openjfx.api.CinemaApiService;

import java.util.Map;

/**
 * CashierDashboardScreen - дашборд кассира (продажи за смену)
 */
public class CashierDashboardScreen {
    private final CinemaApiService apiService;
    private final VBox root;

    public CashierDashboardScreen(CinemaApiService apiService) {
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
                Map<String, Object> stats = apiService.getCashierShiftStats();
                javafx.application.Platform.runLater(() -> {
                    root.getChildren().clear();
                    buildUI(stats);
                });
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    root.getChildren().clear();
                    Label err = new Label("Ошибка: " + e.getMessage());
                    err.setStyle("-fx-text-fill: #ef5350;");
                    root.getChildren().add(err);
                });
            }
        }).start();
    }

    private void buildUI(Map<String, Object> stats) {
        Label title = new Label("Продажи за смену");
        title.getStyleClass().add("page-title");

        String cashierName = stats.getOrDefault("cashierName", "").toString();
        String shiftDate = stats.getOrDefault("shiftDate", "").toString();
        Label subtitle = new Label("Статистика за " + shiftDate +
                (!cashierName.isEmpty() ? " · " + cashierName : ""));
        subtitle.getStyleClass().add("page-subtitle");

        HBox cards = new HBox(12);
        cards.getChildren().addAll(
                createMetricCard("Продано", String.valueOf(stats.getOrDefault("paidTickets", 0)), "#4caf50"),
                createMetricCard("Забронировано", String.valueOf(stats.getOrDefault("bookedTickets", 0)), "#5c6bc0"),
                createMetricCard("Отменено", String.valueOf(stats.getOrDefault("cancelledTickets", 0)), "#ef5350"),
                createMetricCard("Выручка", stats.getOrDefault("revenue", 0) + " ₽", "#ffa726")
        );

        root.getChildren().addAll(title, subtitle, cards);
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

    public VBox getRoot() {
        return root;
    }
}
