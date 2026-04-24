package org.openjfx.screen;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import org.openjfx.api.CinemaApiService;
import org.openjfx.model.*;
import org.openjfx.util.ButtonStyles;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Экран продажи билетов (для CASHIER / ADMIN)
 * Выбор клиента из списка зарегистрированных пользователей
 */
public class TicketSalesScreen {
    private final CinemaApiService apiService;
    private final VBox root;

    private ComboBox<Movie> movieCombo;
    private ComboBox<Session> sessionCombo;
    private Label hallInfoLabel;
    private GridPane seatsGrid;
    private Label statusLabel;

    private Session selectedSession;
    private List<Ticket> occupiedTickets;
    private int selectedRow = -1;
    private int selectedSeat = -1;

    public TicketSalesScreen(CinemaApiService apiService) {
        this.apiService = apiService;
        this.root = new VBox();
        initializeContent();
        loadMovies();
    }

    public Parent getRoot() {
        return root;
    }

    private void initializeContent() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.TOP_CENTER);

        Label titleLabel = new Label("Продажа билетов");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        VBox selectionBox = createSelectionBox();

        hallInfoLabel = new Label("Выберите сеанс");
        hallInfoLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #b5bac1;");

        VBox seatsContainer = createSeatsContainer();

        statusLabel = new Label("Готов");
        statusLabel.setStyle("-fx-text-fill: #b5bac1;");

        content.getChildren().addAll(titleLabel, selectionBox, hallInfoLabel, seatsContainer, statusLabel);
        root.getChildren().add(content);
    }

    private VBox createSelectionBox() {
        VBox box = new VBox(10);
        box.setMaxWidth(600);
        box.setAlignment(Pos.CENTER);

        HBox movieBox = new HBox(10);
        movieBox.setAlignment(Pos.CENTER);
        Label movieLabel = new Label("Фильм:");
        movieLabel.setMinWidth(100);

        movieCombo = new ComboBox<>();
        movieCombo.setPromptText("Выберите фильм");
        movieCombo.setMaxWidth(400);
        movieCombo.setOnAction(e -> onMovieSelected());

        movieBox.getChildren().addAll(movieLabel, movieCombo);

        HBox sessionBox = new HBox(10);
        sessionBox.setAlignment(Pos.CENTER);
        Label sessionLabel = new Label("Сеанс:");
        sessionLabel.setMinWidth(100);

        sessionCombo = new ComboBox<>();
        sessionCombo.setPromptText("Выберите сеанс");
        sessionCombo.setMaxWidth(400);
        sessionCombo.setDisable(true);
        sessionCombo.setOnAction(e -> onSessionSelected());

        sessionBox.getChildren().addAll(sessionLabel, sessionCombo);

        box.getChildren().addAll(movieBox, sessionBox);
        return box;
    }

    private VBox createSeatsContainer() {
        VBox container = new VBox(15);
        container.setAlignment(Pos.TOP_CENTER);
        container.setMaxHeight(400);

        Label screenLabel = new Label("ЭКРАН");
        screenLabel.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #b5bac1; " +
                "-fx-padding: 10; -fx-background-color: #1e1f22; -fx-background-radius: 5;");

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setMaxHeight(300);
        scrollPane.setStyle("-fx-background: #2b2d31; -fx-background-color: #2b2d31;");

        seatsGrid = new GridPane();
        seatsGrid.setHgap(8);
        seatsGrid.setVgap(8);
        seatsGrid.setAlignment(Pos.CENTER);
        seatsGrid.setPadding(new Insets(15));

        scrollPane.setContent(seatsGrid);

        HBox legend = createLegend();

        container.getChildren().addAll(screenLabel, scrollPane, legend);
        return container;
    }

    private HBox createLegend() {
        HBox legend = new HBox(20);
        legend.setAlignment(Pos.CENTER);
        legend.setPadding(new Insets(10));

        legend.getChildren().addAll(
                createLegendItem("Свободно", "#57f287"),
                createLegendItem("Занято", "#ee2d37"),
                createLegendItem("Выбрано", "#5865f2"));

        return legend;
    }

    private HBox createLegendItem(String text, String color) {
        HBox item = new HBox(5);
        item.setAlignment(Pos.CENTER);

        Rectangle rect = new Rectangle(20, 20);
        rect.setFill(Color.web(color));
        rect.setArcWidth(5);
        rect.setArcHeight(5);

        Label label = new Label(text);
        label.setStyle("-fx-text-fill: #b5bac1; -fx-font-size: 12px;");

        item.getChildren().addAll(rect, label);
        return item;
    }

    private void loadMovies() {
        statusLabel.setText("Загрузка фильмов...");

        Thread loadThread = new Thread(() -> {
            try {
                List<Movie> movies = apiService.getAllMovies();
                Platform.runLater(() -> {
                    movieCombo.getItems().clear();
                    movieCombo.getItems().addAll(movies);
                    statusLabel.setText("Готов. Выберите фильм.");
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка загрузки: " + ex.getMessage());
                    showErrorAlert("Ошибка", "Не удалось загрузить список фильмов: " + ex.getMessage());
                });
            }
        });
        loadThread.setDaemon(true);
        loadThread.start();
    }

    private void onMovieSelected() {
        Movie selected = movieCombo.getValue();
        if (selected == null) return;

        statusLabel.setText("Загрузка сеансов...");
        sessionCombo.setDisable(true);
        sessionCombo.getItems().clear();

        Thread loadThread = new Thread(() -> {
            try {
                List<Session> sessions = apiService.getAllSessions();
                List<Session> filtered = sessions.stream()
                        .filter(s -> s.getMovie() != null && s.getMovie().getId().equals(selected.getId()))
                        .toList();
                Platform.runLater(() -> {
                    sessionCombo.getItems().addAll(filtered);
                    sessionCombo.setDisable(false);
                    statusLabel.setText("Выберите сеанс");
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка загрузки: " + ex.getMessage());
                    showErrorAlert("Ошибка", "Не удалось загрузить список сеансов: " + ex.getMessage());
                });
            }
        });
        loadThread.setDaemon(true);
        loadThread.start();
    }

    private void onSessionSelected() {
        selectedSession = sessionCombo.getValue();
        if (selectedSession == null) return;

        Hall hall = selectedSession.getHall();
        if (hall == null) {
            showErrorAlert("Ошибка", "Информация о зале недоступна");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        hallInfoLabel.setText(String.format("Зал: %s | Время: %s | Цена: %.2f руб",
                hall.getName(),
                selectedSession.getStartTime().format(formatter),
                selectedSession.getTicketPrice()));

        loadSeats();
    }

    private void loadSeats() {
        statusLabel.setText("Загрузка карты мест...");

        Thread loadThread = new Thread(() -> {
            try {
                occupiedTickets = apiService.getTicketsBySession(selectedSession.getId());
                Platform.runLater(() -> {
                    renderSeats();
                    statusLabel.setText("Выберите место");
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка загрузки: " + ex.getMessage());
                    showErrorAlert("Ошибка", "Не удалось загрузить карту мест: " + ex.getMessage());
                });
            }
        });
        loadThread.setDaemon(true);
        loadThread.start();
    }

    private void renderSeats() {
        seatsGrid.getChildren().clear();
        selectedRow = -1;
        selectedSeat = -1;

        Hall hall = selectedSession.getHall();
        int rows = hall.getRows();
        int seatsPerRow = hall.getSeatsPerRow();

        for (int row = 1; row <= rows; row++) {
            Label rowLabel = new Label("Ряд " + row);
            rowLabel.setStyle("-fx-text-fill: #b5bac1; -fx-font-size: 12px;");
            seatsGrid.add(rowLabel, 0, row);

            for (int seat = 1; seat <= seatsPerRow; seat++) {
                Button seatButton = createSeatButton(row, seat);
                seatsGrid.add(seatButton, seat, row);
            }
        }
    }

    private Button createSeatButton(int row, int seatNumber) {
        Button button = new Button(String.valueOf(seatNumber));
        button.setMinSize(35, 35);
        button.setMaxSize(35, 35);

        boolean isOccupied = isSeatOccupied(row, seatNumber);

        if (isOccupied) {
            button.setStyle(
                    "-fx-background-color: #ee2d37; -fx-text-fill: white; " +
                    "-fx-background-radius: 5; -fx-cursor: not-allowed;");
            button.setDisable(true);
        } else {
            button.setStyle(
                    "-fx-background-color: #57f287; -fx-text-fill: #1e1f22; " +
                    "-fx-background-radius: 5; -fx-cursor: hand;");

            int finalRow = row;
            int finalSeat = seatNumber;
            button.setOnAction(e -> selectSeat(finalRow, finalSeat, button));
        }

        return button;
    }

    private boolean isSeatOccupied(int row, int seatNumber) {
        if (occupiedTickets == null) return false;
        return occupiedTickets.stream()
                .anyMatch(t -> t.getSeatRow() == row &&
                              t.getSeatNumber() == seatNumber &&
                              !"CANCELLED".equals(t.getStatus()));
    }

    private void selectSeat(int row, int seatNumber, Button button) {
        if (selectedRow != -1 && selectedSeat != -1) {
            Button prevButton = (Button) seatsGrid.getChildren().stream()
                    .filter(node -> GridPane.getRowIndex(node) == selectedRow &&
                                   GridPane.getColumnIndex(node) == selectedSeat)
                    .findFirst().orElse(null);
            if (prevButton != null) {
                prevButton.setStyle(
                        "-fx-background-color: #57f287; -fx-text-fill: #1e1f22; " +
                        "-fx-background-radius: 5; -fx-cursor: hand;");
            }
        }

        selectedRow = row;
        selectedSeat = seatNumber;

        button.setStyle(
                "-fx-background-color: #5865f2; -fx-text-fill: white; " +
                "-fx-background-radius: 5; -fx-cursor: hand;");

        statusLabel.setText(String.format("Выбрано: Ряд %d, Место %d", row, seatNumber));

        showBookingDialog();
    }

    private void showBookingDialog() {
        Dialog<BookingData> dialog = new Dialog<>();
        dialog.setTitle("Бронирование билета");
        dialog.setHeaderText(String.format("Ряд %d, Место %d | Цена: %.2f руб",
                selectedRow, selectedSeat, selectedSession.getTicketPrice()));

        ButtonType bookButtonType = new ButtonType("Забронировать", ButtonBar.ButtonData.OK_DONE);
        ButtonType payButtonType = new ButtonType("Оплатить сразу", ButtonBar.ButtonData.OTHER);
        dialog.getDialogPane().getButtonTypes().addAll(bookButtonType, payButtonType, ButtonType.CANCEL);

        VBox content = new VBox(10);
        content.setPadding(new Insets(20, 100, 10, 10));

        Label label = new Label("Выберите клиента:");
        label.setStyle("-fx-font-weight: bold;");

        // Поле поиска отдельно от ComboBox
        TextField searchField = new TextField();
        searchField.setPromptText("Введите имя или телефон для поиска...");
        searchField.setPrefWidth(350);

        ComboBox<User> clientCombo = new ComboBox<>();
        clientCombo.setPromptText("Список клиентов");
        clientCombo.setPrefWidth(350);

        ProgressIndicator pi = new ProgressIndicator();
        pi.setMaxSize(20, 20);
        content.getChildren().addAll(label, searchField, clientCombo, pi);

        // Загрузка всех клиентов при открытии
        Thread loadThread = new Thread(() -> {
            try {
                List<User> clients = apiService.getClients(null);
                Platform.runLater(() -> {
                    clientCombo.getItems().setAll(clients);
                    content.getChildren().remove(pi);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> content.getChildren().remove(pi));
            }
        });
        loadThread.setDaemon(true);
        loadThread.start();

        // Фильтрация при вводе текста в поле поиска
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.length() >= 2) {
                Thread searchThread = new Thread(() -> {
                    try {
                        List<User> filtered = apiService.getClients(newVal);
                        Platform.runLater(() -> {
                            clientCombo.getItems().setAll(filtered);
                            if (!filtered.isEmpty()) {
                                clientCombo.show();
                            }
                        });
                    } catch (Exception ignored) {}
                });
                searchThread.setDaemon(true);
                searchThread.start();
            } else if (newVal == null || newVal.isEmpty()) {
                Thread resetThread = new Thread(() -> {
                    try {
                        List<User> all = apiService.getClients(null);
                        Platform.runLater(() -> clientCombo.getItems().setAll(all));
                    } catch (Exception ignored) {}
                });
                resetThread.setDaemon(true);
                resetThread.start();
            }
        });

        dialog.getDialogPane().setContent(content);
        Platform.runLater(searchField::requestFocus);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == bookButtonType || dialogButton == payButtonType) {
                User selectedClient = clientCombo.getValue();
                if (selectedClient == null) {
                    showErrorAlert("Ошибка", "Выберите клиента из списка");
                    return null;
                }
                TicketStatus status = dialogButton == payButtonType ? TicketStatus.PAID : TicketStatus.BOOKED;
                return new BookingData(selectedClient, status);
            }
            return null;
        });

        Optional<BookingData> result = dialog.showAndWait();
        result.ifPresent(this::createTicket);
    }

    private void createTicket(BookingData data) {
        Thread createThread = new Thread(() -> {
            try {
                if (data.status == TicketStatus.PAID) {
                    apiService.createTicketWithStatus(
                            selectedSession.getId(), data.client.getId(),
                            selectedRow, selectedSeat, TicketStatus.PAID);
                } else {
                    apiService.createTicket(
                            selectedSession.getId(), data.client.getId(),
                            selectedRow, selectedSeat);
                }

                Platform.runLater(() -> {
                    String statusText = data.status == TicketStatus.PAID ? "продан" : "забронирован";
                    statusLabel.setText("Билет " + statusText + " успешно!");

                    Alert success = new Alert(Alert.AlertType.INFORMATION);
                    success.setTitle("Успех");
                    success.setHeaderText("Билет " + statusText);
                    success.setContentText(String.format(
                            "Клиент: %s\nРяд: %d, Место: %d\nЦена: %.2f руб",
                            data.client.getFullName(), selectedRow, selectedSeat,
                            selectedSession.getTicketPrice()));
                    success.showAndWait();

                    loadSeats();
                });

            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getBestErrorMessage();
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка создания билета", errorMsg);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getMessage() != null ? ex.getMessage() : "Неизвестная ошибка";
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка создания билета", errorMsg);
                });
            }
        });
        createThread.setDaemon(true);
        createThread.start();
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private static class BookingData {
        User client;
        TicketStatus status;

        BookingData(User client, TicketStatus status) {
            this.client = client;
            this.status = status;
        }
    }
}
