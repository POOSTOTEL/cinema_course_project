package org.openjfx.screen;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.openjfx.api.CinemaApiService;
import org.openjfx.model.Ticket;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * ClientTicketsScreen - список билетов клиента с возможностью оплаты
 */
public class ClientTicketsScreen {
    private final CinemaApiService apiService;
    private final VBox root;
    private VBox ticketsList;

    public ClientTicketsScreen(CinemaApiService apiService) {
        this.apiService = apiService;
        this.root = new VBox(16);
        root.setPadding(new Insets(24));
        initializeComponents();
        loadTickets();
    }

    private void initializeComponents() {
        Label title = new Label("Мои билеты");
        title.getStyleClass().add("page-title");

        Label subtitle = new Label("Управление вашими бронированиями и оплата");
        subtitle.getStyleClass().add("page-subtitle");

        Button refreshBtn = new Button("Обновить");
        refreshBtn.getStyleClass().add("neutral-button");
        refreshBtn.setOnAction(e -> loadTickets());

        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(4, title, subtitle);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        header.getChildren().addAll(titleBox, spacer, refreshBtn);

        ticketsList = new VBox(10);

        ScrollPane scrollPane = new ScrollPane(ticketsList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.getChildren().addAll(header, scrollPane);
    }

    private void loadTickets() {
        ticketsList.getChildren().clear();
        ProgressIndicator loading = new ProgressIndicator();
        loading.setMaxSize(28, 28);
        VBox loadBox = new VBox(loading);
        loadBox.setAlignment(Pos.CENTER);
        loadBox.setPadding(new Insets(24));
        ticketsList.getChildren().add(loadBox);

        new Thread(() -> {
            try {
                List<Ticket> tickets = apiService.getMyTickets();
                Platform.runLater(() -> {
                    ticketsList.getChildren().clear();
                    if (tickets.isEmpty()) {
                        Label empty = new Label("У вас пока нет билетов");
                        empty.setStyle("-fx-text-fill: #6b6e75; -fx-font-size: 14px;");
                        ticketsList.getChildren().add(empty);
                        return;
                    }
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
                    for (Ticket t : tickets) {
                        HBox card = new HBox(16);
                        card.setPadding(new Insets(16));
                        card.setAlignment(Pos.CENTER_LEFT);
                        card.setStyle(
                            "-fx-background-color: #25262b; -fx-background-radius: 8;" +
                            "-fx-border-color: #373a40; -fx-border-width: 1; -fx-border-radius: 8;");

                        VBox info = new VBox(4);
                        String movieName = t.getSession() != null && t.getSession().getMovie() != null
                                ? t.getSession().getMovie().getTitle() : "—";
                        Label movieLabel = new Label(movieName);
                        movieLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #e1e3e8;");

                        String time = t.getSession() != null ? fmt.format(t.getSession().getStartTime()) : "—";
                        String hall = t.getSession() != null && t.getSession().getHall() != null
                                ? t.getSession().getHall().getName() : "—";
                        String price = t.getSession() != null
                                ? t.getSession().getTicketPrice() + " ₽" : "";
                        Label detailsLabel = new Label(time + "  ·  " + hall +
                                "  ·  Ряд " + t.getSeatRow() + " Место " + t.getSeatNumber() +
                                "  ·  " + price);
                        detailsLabel.setStyle("-fx-text-fill: #909399; -fx-font-size: 12px;");

                        String statusText = t.getStatus() != null ? t.getStatus() : "BOOKED";
                        String statusDisplay;
                        String badgeClass;
                        switch (statusText) {
                            case "PAID":
                                statusDisplay = "Оплачен";
                                badgeClass = "badge-success";
                                break;
                            case "CANCELLED":
                                statusDisplay = "Отменён";
                                badgeClass = "badge-danger";
                                break;
                            default:
                                statusDisplay = "Забронирован";
                                badgeClass = "badge-warning";
                                break;
                        }
                        Label statusLabel = new Label(statusDisplay);
                        statusLabel.getStyleClass().add(badgeClass);

                        info.getChildren().addAll(movieLabel, detailsLabel, statusLabel);
                        HBox.setHgrow(info, Priority.ALWAYS);

                        card.getChildren().add(info);

                        // Кнопка "Оплатить" для забронированных билетов
                        if ("BOOKED".equals(statusText)) {
                            Button payBtn = new Button("Оплатить");
                            payBtn.getStyleClass().add("primary-button");
                            payBtn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; " +
                                    "-fx-background-radius: 6; -fx-padding: 8 16; -fx-font-weight: bold;");
                            payBtn.setOnAction(e -> showPaymentDialog(t));
                            card.getChildren().add(payBtn);
                        }

                        ticketsList.getChildren().add(card);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    ticketsList.getChildren().clear();
                    Label err = new Label("Ошибка: " + e.getMessage());
                    err.setStyle("-fx-text-fill: #ef5350;");
                    ticketsList.getChildren().add(err);
                });
            }
        }).start();
    }

    private void showPaymentDialog(Ticket ticket) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Оплата билета");

        String movieName = ticket.getSession() != null && ticket.getSession().getMovie() != null
                ? ticket.getSession().getMovie().getTitle() : "—";
        String price = ticket.getSession() != null
                ? ticket.getSession().getTicketPrice().toString() : "0";

        dialog.setHeaderText("Оплата: " + movieName + "\n" +
                "Ряд " + ticket.getSeatRow() + " Место " + ticket.getSeatNumber() + "\n" +
                "Сумма: " + price + " ₽");

        ButtonType payButtonType = new ButtonType("Оплатить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(payButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 80, 10, 10));

        TextField cardField = new TextField();
        cardField.setPromptText("0000 0000 0000 0000");
        cardField.setMaxWidth(220);

        // Маска: показываем только последние 4 цифры при вводе
        cardField.textProperty().addListener((obs, oldVal, newVal) -> {
            // Только цифры и пробелы
            String digits = newVal.replaceAll("[^0-9]", "");
            if (digits.length() > 16) digits = digits.substring(0, 16);
            StringBuilder formatted = new StringBuilder();
            for (int i = 0; i < digits.length(); i++) {
                if (i > 0 && i % 4 == 0) formatted.append(" ");
                formatted.append(digits.charAt(i));
            }
            if (!formatted.toString().equals(newVal)) {
                cardField.setText(formatted.toString());
                cardField.positionCaret(formatted.length());
            }
        });

        TextField expiryField = new TextField();
        expiryField.setPromptText("ММ/ГГ");
        expiryField.setMaxWidth(80);

        TextField cvcField = new TextField();
        cvcField.setPromptText("CVC");
        cvcField.setMaxWidth(60);

        grid.add(new Label("Номер карты:"), 0, 0);
        grid.add(cardField, 1, 0);
        grid.add(new Label("Срок:"), 0, 1);

        HBox expiryAndCvc = new HBox(10, expiryField, new Label("CVC:"), cvcField);
        expiryAndCvc.setAlignment(Pos.CENTER_LEFT);
        grid.add(expiryAndCvc, 1, 1);

        dialog.getDialogPane().setContent(grid);
        Platform.runLater(cardField::requestFocus);

        dialog.setResultConverter(btn -> {
            if (btn == payButtonType) {
                String digits = cardField.getText().replaceAll("[^0-9]", "");
                if (digits.length() < 16) {
                    new Alert(Alert.AlertType.ERROR, "Введите 16 цифр номера карты", ButtonType.OK).showAndWait();
                    return null;
                }
                if (expiryField.getText().isBlank() || cvcField.getText().isBlank()) {
                    new Alert(Alert.AlertType.ERROR, "Заполните срок действия и CVC", ButtonType.OK).showAndWait();
                    return null;
                }
                return digits.substring(digits.length() - 4);
            }
            return null;
        });

        dialog.showAndWait().ifPresent(lastFour -> processPayment(ticket, lastFour));
    }

    private void processPayment(Ticket ticket, String lastFour) {
        // Создаём модальное окно прогресса как Stage
        javafx.stage.Stage progressStage = new javafx.stage.Stage();
        progressStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        progressStage.setTitle("Обработка платежа");
        progressStage.setResizable(false);

        VBox progressBox = new VBox(16);
        progressBox.setAlignment(Pos.CENTER);
        progressBox.setPadding(new Insets(32));
        ProgressIndicator pi = new ProgressIndicator();
        pi.setMaxSize(48, 48);
        Label progressLabel = new Label("Обработка платежа...");
        progressLabel.setStyle("-fx-font-size: 14px;");
        progressBox.getChildren().addAll(pi, progressLabel);

        javafx.scene.Scene progressScene = new javafx.scene.Scene(progressBox, 280, 150);
        progressStage.setScene(progressScene);
        progressStage.setOnCloseRequest(e -> e.consume()); // Запрещаем закрытие вручную
        progressStage.show();

        new Thread(() -> {
            try {
                Thread.sleep(1500);

                Map<String, Object> result = apiService.payTicket(ticket.getId(), lastFour);

                Platform.runLater(() -> {
                    progressStage.close();

                    String txnId = String.valueOf(result.getOrDefault("transactionId", ""));
                    String amount = String.valueOf(result.getOrDefault("amount", ""));

                    Alert success = new Alert(Alert.AlertType.INFORMATION);
                    success.setTitle("Оплата успешна");
                    success.setHeaderText("Билет оплачен!");
                    success.setContentText(
                            "Сумма: " + amount + " ₽\n" +
                            "Карта: ****" + lastFour + "\n" +
                            "Транзакция: " + txnId);
                    success.showAndWait();

                    loadTickets();
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    progressStage.close();
                    new Alert(Alert.AlertType.ERROR, "Ошибка оплаты: " + ex.getMessage(), ButtonType.OK).showAndWait();
                });
            }
        }).start();
    }

    public VBox getRoot() {
        return root;
    }
}
