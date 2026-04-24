package org.openjfx.screen;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.openjfx.api.CinemaApiService;
import org.openjfx.model.Session;
import org.openjfx.model.User;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * ClientAfishaScreen - афиша сеансов для клиента с возможностью бронирования.
 * Данные клиента (имя, телефон) берутся автоматически из профиля.
 */
public class ClientAfishaScreen {
    private final CinemaApiService apiService;
    private final User currentUser;
    private final VBox root;
    private VBox sessionsList;

    public ClientAfishaScreen(CinemaApiService apiService, User currentUser) {
        this.apiService = apiService;
        this.currentUser = currentUser;
        this.root = new VBox(16);
        root.setPadding(new Insets(24));
        initializeComponents();
        loadSessions();
    }

    private void initializeComponents() {
        Label title = new Label("Афиша кинотеатра");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Выберите сеанс для бронирования");
        subtitle.getStyleClass().add("page-subtitle");

        Button refreshBtn = new Button("Обновить");
        refreshBtn.getStyleClass().add("neutral-button");
        refreshBtn.setOnAction(e -> loadSessions());

        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(4, title, subtitle);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(titleBox, spacer, refreshBtn);

        sessionsList = new VBox(10);

        ScrollPane scrollPane = new ScrollPane(sessionsList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.getChildren().addAll(header, scrollPane);
    }

    private void loadSessions() {
        sessionsList.getChildren().clear();
        ProgressIndicator loading = new ProgressIndicator();
        loading.setMaxSize(28, 28);
        VBox loadBox = new VBox(loading);
        loadBox.setAlignment(Pos.CENTER);
        loadBox.setPadding(new Insets(24));
        sessionsList.getChildren().add(loadBox);

        new Thread(() -> {
            try {
                List<Session> sessions = apiService.getAllSessions();
                javafx.application.Platform.runLater(() -> {
                    sessionsList.getChildren().clear();
                    if (sessions.isEmpty()) {
                        Label empty = new Label("Нет доступных сеансов");
                        empty.setStyle("-fx-text-fill: #6b6e75; -fx-font-size: 14px;");
                        sessionsList.getChildren().add(empty);
                        return;
                    }
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
                    for (Session s : sessions) {
                        HBox card = new HBox(16);
                        card.setPadding(new Insets(16));
                        card.setAlignment(Pos.CENTER_LEFT);
                        card.setStyle(
                            "-fx-background-color: #25262b; -fx-background-radius: 8;" +
                            "-fx-border-color: #373a40; -fx-border-width: 1; -fx-border-radius: 8;");

                        VBox info = new VBox(4);
                        Label movieTitle = new Label(s.getMovie() != null ? s.getMovie().getTitle() : "—");
                        movieTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #e1e3e8;");

                        String hallName = s.getHall() != null ? s.getHall().getName() : "—";
                        String duration = s.getMovie() != null ? s.getMovie().getDuration() + " мин" : "";
                        Label details = new Label(fmt.format(s.getStartTime()) + "  ·  " + hallName + "  ·  " + duration);
                        details.setStyle("-fx-text-fill: #909399; -fx-font-size: 12px;");

                        Label price = new Label(s.getTicketPrice() + " ₽");
                        price.setStyle("-fx-text-fill: #4caf50; -fx-font-size: 14px; -fx-font-weight: bold;");

                        info.getChildren().addAll(movieTitle, details, price);
                        HBox.setHgrow(info, Priority.ALWAYS);

                        Button bookBtn = new Button("Забронировать");
                        bookBtn.getStyleClass().add("primary-button");
                        bookBtn.setOnAction(e -> openBookingDialog(s));

                        card.getChildren().addAll(info, bookBtn);
                        sessionsList.getChildren().add(card);
                    }
                });
            } catch (Exception e) {
                javafx.application.Platform.runLater(() -> {
                    sessionsList.getChildren().clear();
                    Label err = new Label("Ошибка: " + e.getMessage());
                    err.setStyle("-fx-text-fill: #ef5350;");
                    sessionsList.getChildren().add(err);
                });
            }
        }).start();
    }

    private void openBookingDialog(Session session) {
        try {
            List<org.openjfx.model.Ticket> occupied = apiService.getTicketsBySession(session.getId());
            SeatSelectionDialog dialog = new SeatSelectionDialog(session.getHall(), occupied);
            dialog.showAndWait().ifPresent(seat -> {
                int row = seat.row;
                int number = seat.seat;

                // Подтверждение бронирования — данные клиента из профиля
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Подтверждение бронирования");
                confirm.setHeaderText("Забронировать билет?");
                confirm.setContentText(String.format(
                        "Фильм: %s\nЗал: %s\nМесто: Ряд %d, Место %d\nЦена: %s ₽\n\nКлиент: %s",
                        session.getMovie() != null ? session.getMovie().getTitle() : "—",
                        session.getHall() != null ? session.getHall().getName() : "—",
                        row, number,
                        session.getTicketPrice(),
                        currentUser.getFullName()));

                confirm.showAndWait().ifPresent(btn -> {
                    if (btn == ButtonType.OK) {
                        try {
                            apiService.createTicket(session.getId(), currentUser.getId(), row, number);
                            Alert ok = new Alert(Alert.AlertType.INFORMATION,
                                    "Билет забронирован! Оплатить можно в разделе \"Мои билеты\".",
                                    ButtonType.OK);
                            ok.showAndWait();
                            loadSessions();
                        } catch (Exception ex) {
                            new Alert(Alert.AlertType.ERROR, "Ошибка: " + ex.getMessage(), ButtonType.OK).showAndWait();
                        }
                    }
                });
            });
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Ошибка загрузки мест: " + e.getMessage(), ButtonType.OK).showAndWait();
        }
    }

    public VBox getRoot() {
        return root;
    }
}
