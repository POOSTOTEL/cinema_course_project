package org.openjfx.screen;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import org.openjfx.api.CinemaApiService;
import org.openjfx.model.Ticket;
import org.openjfx.model.TicketStatus;
import org.openjfx.util.ButtonStyles;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Экран управления билетами (для ADMIN и CASHIER)
 */
public class TicketsManagementScreen {
    private final CinemaApiService apiService;
    private final VBox root;
    
    private TableView<Ticket> ticketsTable;
    private Label statusLabel;
    
    public TicketsManagementScreen(CinemaApiService apiService) {
        this.apiService = apiService;
        this.root = new VBox();
        initializeContent();
        loadTickets();
    }
    
    public Parent getRoot() {
        return root;
    }
    
    private void initializeContent() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.TOP_CENTER);
        
        // Заголовок
        Label titleLabel = new Label("Управление билетами");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        // Кнопки управления
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button changeStatusButton = new Button("Изменить статус");
        ButtonStyles.applyPrimaryStyle(changeStatusButton);
        changeStatusButton.setOnAction(e -> showChangeStatusDialog());
        
        Button viewDetailsButton = new Button("Подробности");
        ButtonStyles.applyNeutralStyle(viewDetailsButton);
        viewDetailsButton.setOnAction(e -> showDetailsDialog());
        
        Button cancelButton = new Button("Отменить билет");
        ButtonStyles.applyDangerStyle(cancelButton);
        cancelButton.setOnAction(e -> cancelTicket());
        
        Button refreshButton = new Button("Обновить");
        ButtonStyles.applyNeutralStyle(refreshButton);
        refreshButton.setOnAction(e -> loadTickets());
        
        buttonBox.getChildren().addAll(changeStatusButton, viewDetailsButton, cancelButton, refreshButton);
        
        // Таблица билетов
        ticketsTable = new TableView<>();
        ticketsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // Колонка: Фильм
        TableColumn<Ticket, String> movieColumn = new TableColumn<>("Фильм");
        movieColumn.setCellValueFactory(data -> {
            Ticket ticket = data.getValue();
            if (ticket.getSession() != null && ticket.getSession().getMovie() != null) {
                return new javafx.beans.property.SimpleStringProperty(ticket.getSession().getMovie().getTitle());
            }
            return new javafx.beans.property.SimpleStringProperty("Н/Д");
        });
        movieColumn.setMinWidth(150);
        
        // Колонка: Зал
        TableColumn<Ticket, String> hallColumn = new TableColumn<>("Зал");
        hallColumn.setCellValueFactory(data -> {
            Ticket ticket = data.getValue();
            if (ticket.getSession() != null && ticket.getSession().getHall() != null) {
                return new javafx.beans.property.SimpleStringProperty(ticket.getSession().getHall().getName());
            }
            return new javafx.beans.property.SimpleStringProperty("Н/Д");
        });
        hallColumn.setMinWidth(100);
        
        // Колонка: Время сеанса
        TableColumn<Ticket, String> timeColumn = new TableColumn<>("Время сеанса");
        timeColumn.setCellValueFactory(data -> {
            Ticket ticket = data.getValue();
            if (ticket.getSession() != null && ticket.getSession().getStartTime() != null) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
                return new javafx.beans.property.SimpleStringProperty(
                    ticket.getSession().getStartTime().format(formatter));
            }
            return new javafx.beans.property.SimpleStringProperty("Н/Д");
        });
        timeColumn.setMinWidth(140);
        
        TableColumn<Ticket, String> clientColumn = new TableColumn<>("Клиент");
        clientColumn.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        clientColumn.setMinWidth(120);
        
        TableColumn<Ticket, String> phoneColumn = new TableColumn<>("Телефон");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("clientPhone"));
        phoneColumn.setMinWidth(110);
        
        TableColumn<Ticket, String> seatColumn = new TableColumn<>("Место");
        seatColumn.setCellValueFactory(data -> {
            Ticket ticket = data.getValue();
            String seat = "Ряд " + ticket.getSeatRow() + ", Место " + ticket.getSeatNumber();
            return new javafx.beans.property.SimpleStringProperty(seat);
        });
        seatColumn.setMinWidth(120);
        
        TableColumn<Ticket, String> statusColumn = new TableColumn<>("Статус");
        statusColumn.setCellValueFactory(data -> {
            String status = getStatusDisplayName(data.getValue().getStatus());
            return new javafx.beans.property.SimpleStringProperty(status);
        });
        statusColumn.setMinWidth(100);
        
        // Цветовая кодировка статусов
        statusColumn.setCellFactory(column -> new TableCell<Ticket, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    
                    Ticket ticket = getTableView().getItems().get(getIndex());
                    if (ticket != null && ticket.getStatus() != null) {
                        switch (ticket.getStatus()) {
                            case "BOOKED":
                                setStyle("-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                                break;
                            case "PAID":
                                setStyle("-fx-text-fill: #57f287; -fx-font-weight: bold;");
                                break;
                            case "CANCELLED":
                                setStyle("-fx-text-fill: #ee2d37; -fx-font-weight: bold;");
                                break;
                            default:
                                setStyle("");
                        }
                    }
                }
            }
        });
        
        TableColumn<Ticket, String> dateColumn = new TableColumn<>("Дата покупки");
        dateColumn.setCellValueFactory(data -> {
            if (data.getValue().getCreatedAt() != null) {
                String formatted = data.getValue().getCreatedAt()
                        .format(DateTimeFormatter.ofPattern("dd.MM HH:mm"));
                return new javafx.beans.property.SimpleStringProperty(formatted);
            }
            return new javafx.beans.property.SimpleStringProperty("N/A");
        });
        dateColumn.setMinWidth(100);
        
        // Порядок колонок: Фильм, Зал, Время сеанса, Место, Клиент, Телефон, Статус, Дата покупки
        ticketsTable.getColumns().addAll(movieColumn, hallColumn, timeColumn, seatColumn, 
                                          clientColumn, phoneColumn, statusColumn, dateColumn);
        
        VBox.setVgrow(ticketsTable, Priority.ALWAYS);
        
        // Статус бар
        statusLabel = new Label("Готов");
        statusLabel.setStyle("-fx-text-fill: #b5bac1;");
        
        content.getChildren().addAll(titleLabel, buttonBox, ticketsTable, statusLabel);
        root.getChildren().add(content);
    }
    
    private String getStatusDisplayName(String status) {
        if (status == null) return "Н/Д";
        switch (status) {
            case "BOOKED": return "Забронирован";
            case "PAID": return "Оплачен";
            case "CANCELLED": return "Отменён";
            default: return status;
        }
    }
    
    private void loadTickets() {
        statusLabel.setText("Загрузка билетов...");
        
        Thread loadThread = new Thread(() -> {
            try {
                List<Ticket> tickets = apiService.getAllTickets();
                
                Platform.runLater(() -> {
                    ticketsTable.getItems().clear();
                    ticketsTable.getItems().addAll(tickets);
                    statusLabel.setText("Загружено билетов: " + tickets.size());
                });
                
            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getBestErrorMessage();
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка загрузки билетов", errorMsg);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getMessage() != null ? ex.getMessage() : "Неизвестная ошибка";
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка загрузки билетов", errorMsg);
                });
            }
        });
        loadThread.setDaemon(true);
        loadThread.start();
    }
    
    private void showChangeStatusDialog() {
        Ticket selected = ticketsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorAlert("Ошибка", "Выберите билет для изменения статуса");
            return;
        }
        
        Dialog<TicketStatus> dialog = new Dialog<>();
        dialog.setTitle("Изменить статус билета");
        dialog.setHeaderText("Клиент: " + selected.getClientName() + "\nТекущий статус: " + getStatusDisplayName(selected.getStatus()));
        
        ButtonType changeButtonType = new ButtonType("Изменить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(changeButtonType, ButtonType.CANCEL);
        
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        
        Label label = new Label("Выберите новый статус:");
        
        ComboBox<TicketStatus> statusCombo = new ComboBox<>();
        statusCombo.setPromptText("Выберите статус");
        statusCombo.setPrefWidth(250);

        // Показываем только допустимые п��реходы
        try {
            TicketStatus currentStatus = TicketStatus.valueOf(selected.getStatus());
            switch (currentStatus) {
                case BOOKED:
                    statusCombo.getItems().addAll(TicketStatus.PAID, TicketStatus.CANCELLED);
                    break;
                case PAID:
                    statusCombo.getItems().add(TicketStatus.CANCELLED);
                    break;
                default:
                    // CANCELLED — переходов нет
                    break;
            }
        } catch (Exception e) {
            statusCombo.getItems().addAll(TicketStatus.values());
        }
        
        content.getChildren().addAll(label, statusCombo);
        dialog.getDialogPane().setContent(content);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == changeButtonType) {
                return statusCombo.getValue();
            }
            return null;
        });
        
        Optional<TicketStatus> result = dialog.showAndWait();
        result.ifPresent(newStatus -> changeTicketStatus(selected, newStatus));
    }
    
    private void changeTicketStatus(Ticket ticket, TicketStatus newStatus) {
        Thread changeThread = new Thread(() -> {
            try {
                Ticket updated = apiService.updateTicketStatus(ticket.getId(), newStatus);
                
                Platform.runLater(() -> {
                    statusLabel.setText("Статус билета изменён на: " + getStatusDisplayName(updated.getStatus()));
                    loadTickets();
                    
                    Alert info = new Alert(Alert.AlertType.INFORMATION);
                    info.setTitle("Успех");
                    info.setHeaderText("Статус изменён");
                    info.setContentText("Статус билета успешно изменён на: " + getStatusDisplayName(updated.getStatus()));
                    info.showAndWait();
                });
                
            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getBestErrorMessage();
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка изменения статуса", errorMsg);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getMessage() != null ? ex.getMessage() : "Неизвестная ошибка";
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка изменения статуса", errorMsg);
                });
            }
        });
        changeThread.setDaemon(true);
        changeThread.start();
    }
    
    private void cancelTicket() {
        Ticket selected = ticketsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorAlert("Ошибка", "Выберите билет для отмены");
            return;
        }
        
        if ("CANCELLED".equals(selected.getStatus())) {
            showErrorAlert("Ошибка", "Билет уже отменён");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Отменить билет?");
        confirm.setContentText("Билет клиента \"" + selected.getClientName() + "\" будет отменён.\nМесто станет свободным.");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            changeTicketStatus(selected, TicketStatus.CANCELLED);
        }
    }
    
    private void showDetailsDialog() {
        Ticket selected = ticketsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorAlert("Ошибка", "Выберите билет для просмотра подробностей");
            return;
        }
        
        Alert details = new Alert(Alert.AlertType.INFORMATION);
        details.setTitle("Подробности билета");
        details.setHeaderText("Информация о билете");
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        
        StringBuilder content = new StringBuilder();
        
        // Информация о сеансе
        if (selected.getSession() != null) {
            content.append("═══ ИНФОРМАЦИЯ О СЕАНСЕ ═══\n\n");
            
            if (selected.getSession().getMovie() != null) {
                content.append("🎬 Фильм: ").append(selected.getSession().getMovie().getTitle()).append("\n");
                content.append("⏱️  Длительность: ").append(selected.getSession().getMovie().getDuration()).append(" мин.\n");
            }
            
            if (selected.getSession().getHall() != null) {
                content.append("🏛️  Зал: ").append(selected.getSession().getHall().getName()).append("\n");
            }
            
            if (selected.getSession().getStartTime() != null) {
                content.append("🕐 Время начала: ").append(selected.getSession().getStartTime().format(formatter)).append("\n");
            }
            
            content.append("💰 Цена билета: ").append(selected.getSession().getTicketPrice()).append(" руб.\n\n");
        }
        
        // Информация о билете
        content.append("═══ ИНФОРМАЦИЯ О БИЛЕТЕ ═══\n\n");
        content.append("👤 Клиент: ").append(selected.getClientName()).append("\n");
        content.append("📞 Телефон: ").append(selected.getClientPhone()).append("\n");
        content.append("💺 Место: Ряд ").append(selected.getSeatRow())
                .append(", Место ").append(selected.getSeatNumber()).append("\n");
        content.append("📊 Статус: ").append(getStatusDisplayName(selected.getStatus())).append("\n");
        
        if (selected.getCreatedAt() != null) {
            content.append("📅 Куплен: ").append(selected.getCreatedAt().format(formatter)).append("\n");
        }
        
        if (selected.getUpdatedAt() != null) {
            content.append("🔄 Изменён: ").append(selected.getUpdatedAt().format(formatter)).append("\n");
        }
        
        details.setContentText(content.toString());
        details.showAndWait();
    }
    
    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

