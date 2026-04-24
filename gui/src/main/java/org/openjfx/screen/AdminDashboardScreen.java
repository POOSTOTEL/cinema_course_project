package org.openjfx.screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.openjfx.api.CinemaApiService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * AdminDashboardScreen - дашборд аналитики для администратора
 */
public class AdminDashboardScreen {
    private final CinemaApiService apiService;
    private final VBox root;
    private VBox contentArea;
    private DatePicker fromDate;
    private DatePicker toDate;

    public AdminDashboardScreen(CinemaApiService apiService) {
        this.apiService = apiService;
        this.root = new VBox(16);
        root.setPadding(new Insets(24));
        initializeComponents();
        loadDashboard();
    }

    private void initializeComponents() {
        Label title = new Label("Аналитика");
        title.getStyleClass().add("page-title");

        // Фильтры
        HBox filters = new HBox(12);
        filters.setAlignment(Pos.CENTER_LEFT);
        filters.setPadding(new Insets(12, 16, 12, 16));
        filters.setStyle(
            "-fx-background-color: #25262b; -fx-background-radius: 8;" +
            "-fx-border-color: #373a40; -fx-border-width: 1; -fx-border-radius: 8;");

        Label fromLabel = new Label("С:");
        fromLabel.setStyle("-fx-text-fill: #909399; -fx-font-size: 13px;");
        fromDate = new DatePicker(LocalDate.now().minusMonths(1));
        fromDate.setPrefWidth(150);

        Label toLabel = new Label("По:");
        toLabel.setStyle("-fx-text-fill: #909399; -fx-font-size: 13px;");
        toDate = new DatePicker(LocalDate.now());
        toDate.setPrefWidth(150);

        Button applyBtn = new Button("Применить");
        applyBtn.getStyleClass().add("primary-button");
        applyBtn.setOnAction(e -> loadDashboard());

        filters.getChildren().addAll(fromLabel, fromDate, toLabel, toDate, applyBtn);

        contentArea = new VBox(16);

        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.getChildren().addAll(title, filters, scrollPane);
    }

    @SuppressWarnings("unchecked")
    private void loadDashboard() {
        contentArea.getChildren().clear();
        ProgressIndicator loading = new ProgressIndicator();
        loading.setMaxSize(32, 32);
        VBox loadBox = new VBox(loading);
        loadBox.setAlignment(Pos.CENTER);
        loadBox.setPadding(new Insets(32));
        contentArea.getChildren().add(loadBox);

        new Thread(() -> {
            try {
                String from = fromDate.getValue() != null ? fromDate.getValue().toString() : null;
                String to = toDate.getValue() != null ? toDate.getValue().toString() : null;
                Map<String, Object> data = apiService.getAdminDashboard(from, to);

                javafx.application.Platform.runLater(() -> {
                    contentArea.getChildren().clear();
                    buildDashboard(data);
                });
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    contentArea.getChildren().clear();
                    Label err = new Label("Ошибка: " + e.getMessage());
                    err.setStyle("-fx-text-fill: #ef5350;");
                    contentArea.getChildren().add(err);
                });
            }
        }).start();
    }

    @SuppressWarnings("unchecked")
    private void buildDashboard(Map<String, Object> data) {
        // Метрики из вложенного объекта sales
        @SuppressWarnings("unchecked")
        Map<String, Object> sales = data.get("sales") instanceof Map
                ? (Map<String, Object>) data.get("sales") : Map.of();

        HBox metricsCards = new HBox(12);
        metricsCards.getChildren().addAll(
                createMetricCard("Оплачено", String.valueOf(sales.getOrDefault("paidTickets", 0)), "#4caf50"),
                createMetricCard("Забронировано", String.valueOf(sales.getOrDefault("bookedTickets", 0)), "#5c6bc0"),
                createMetricCard("Отменено", String.valueOf(sales.getOrDefault("cancelledTickets", 0)), "#ef5350"),
                createMetricCard("Выр��чка", sales.getOrDefault("totalRevenue", 0) + " ₽", "#ffa726")
        );
        contentArea.getChildren().add(metricsCards);

        // Загрузка залов
        Object hallsObj = data.get("hallOccupancy");
        if (hallsObj instanceof List<?> halls && !halls.isEmpty()) {
            VBox hallsSection = createSection("Загрузка залов");
            for (Object item : halls) {
                if (item instanceof Map<?, ?>) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> h = (Map<String, Object>) item;
                    String hallName = String.valueOf(h.getOrDefault("hallName", "—"));
                    Number occupancy = (Number) h.getOrDefault("occupancyPercent", 0);
                    int pct = occupancy.intValue();

                    HBox row = new HBox(12);
                    row.setAlignment(Pos.CENTER_LEFT);

                    Label nameLabel = new Label(hallName);
                    nameLabel.setStyle("-fx-text-fill: #e1e3e8; -fx-font-size: 13px;");
                    nameLabel.setMinWidth(120);

                    ProgressBar bar = new ProgressBar(pct / 100.0);
                    bar.setPrefWidth(200);
                    bar.setPrefHeight(8);
                    HBox.setHgrow(bar, Priority.ALWAYS);

                    Label pctLabel = new Label(pct + "%");
                    pctLabel.setStyle("-fx-text-fill: #909399; -fx-font-size: 13px;");
                    pctLabel.setMinWidth(45);

                    row.getChildren().addAll(nameLabel, bar, pctLabel);
                    hallsSection.getChildren().add(row);
                }
            }
            contentArea.getChildren().add(hallsSection);
        }

        // Топ фильмов
        Object topObj = data.get("topMovies");
        if (topObj instanceof List<?> topMovies && !topMovies.isEmpty()) {
            VBox topSection = createSection("Топ фильмов");
            int rank = 1;
            for (Object item : topMovies) {
                if (item instanceof Map<?, ?>) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> m = (Map<String, Object>) item;
                    String movieTitle = String.valueOf(m.getOrDefault("title", "—"));
                    String ticketsSold = String.valueOf(m.getOrDefault("ticketCount", 0));
                    String revenue = String.valueOf(m.getOrDefault("revenue", 0));

                    HBox row = new HBox(12);
                    row.setAlignment(Pos.CENTER_LEFT);
                    row.setPadding(new Insets(6, 0, 6, 0));

                    Label rankLabel = new Label("#" + rank);
                    rankLabel.setStyle("-fx-text-fill: #ffa726; -fx-font-weight: bold; -fx-font-size: 14px;");
                    rankLabel.setMinWidth(32);

                    Label titleLabel = new Label(movieTitle);
                    titleLabel.setStyle("-fx-text-fill: #e1e3e8; -fx-font-size: 13px;");
                    HBox.setHgrow(titleLabel, Priority.ALWAYS);

                    Label salesLabel = new Label(ticketsSold + " билетов");
                    salesLabel.setStyle("-fx-text-fill: #909399; -fx-font-size: 12px;");
                    salesLabel.setMinWidth(80);

                    Label revLabel = new Label(revenue + " ₽");
                    revLabel.setStyle("-fx-text-fill: #4caf50; -fx-font-size: 12px; -fx-font-weight: bold;");
                    revLabel.setMinWidth(80);

                    row.getChildren().addAll(rankLabel, titleLabel, salesLabel, revLabel);
                    topSection.getChildren().add(row);
                    rank++;
                }
            }
            contentArea.getChildren().add(topSection);
        }

        // Продажи по дням
        Object salesByDayObj = data.get("salesByDay");
        if (salesByDayObj instanceof Map<?, ?> salesByDay && !salesByDay.isEmpty()) {
            VBox salesSection = createSection("Продажи по дням");
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) salesByDay).entrySet()) {
                HBox row = new HBox(12);
                row.setAlignment(Pos.CENTER_LEFT);

                Label dateLabel = new Label(String.valueOf(entry.getKey()));
                dateLabel.setStyle("-fx-text-fill: #909399; -fx-font-size: 12px;");
                dateLabel.setMinWidth(90);

                int count = ((Number) entry.getValue()).intValue();
                HBox bar = new HBox();
                bar.setMinHeight(16);
                bar.setMinWidth(Math.max(count * 20, 4));
                bar.setMaxWidth(Math.max(count * 20, 4));
                bar.setStyle("-fx-background-color: #5c6bc0; -fx-background-radius: 4;");

                Label countLabel = new Label(String.valueOf(count));
                countLabel.setStyle("-fx-text-fill: #e1e3e8; -fx-font-size: 12px;");

                row.getChildren().addAll(dateLabel, bar, countLabel);
                salesSection.getChildren().add(row);
            }
            contentArea.getChildren().add(salesSection);
        }
    }

    private VBox createMetricCard(String label, String value, String color) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(16));
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMinWidth(140);
        HBox.setHgrow(card, Priority.ALWAYS);
        card.setStyle(
            "-fx-background-color: #25262b; -fx-background-radius: 12;" +
            "-fx-border-color: #373a40; -fx-border-width: 1; -fx-border-radius: 12;");

        Label valLabel = new Label(value);
        valLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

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
