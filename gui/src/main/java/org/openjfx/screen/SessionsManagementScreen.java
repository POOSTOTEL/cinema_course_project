package org.openjfx.screen;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import org.openjfx.api.CinemaApiService;
import org.openjfx.model.Hall;
import org.openjfx.model.Movie;
import org.openjfx.model.Session;
import org.openjfx.util.ButtonStyles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Экран управления сеансами (для MANAGER)
 * Позволяет создавать сеансы, привязывая фильм, зал, время и цену
 */
public class SessionsManagementScreen {
    private final CinemaApiService apiService;
    private final VBox root;

    private TableView<Session> sessionsTable;
    private Label statusLabel;
    private List<Movie> allMovies;
    private List<Hall> allHalls;

    public SessionsManagementScreen(CinemaApiService apiService) {
        this.apiService = apiService;
        this.root = new VBox();
        initializeContent();
        loadData();
    }

    public Parent getRoot() {
        return root;
    }

    private void initializeContent() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.TOP_CENTER);

        // Заголовок
        Label titleLabel = new Label("Управление сеансами");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        // Кнопки управления
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button addButton = new Button("Создать сеанс");
        ButtonStyles.applyPrimaryStyle(addButton);
        addButton.setOnAction(e -> showAddDialog());

        Button editButton = new Button("Редактировать");
        ButtonStyles.applyNeutralStyle(editButton);
        editButton.setOnAction(e -> showEditDialog());

        Button deleteButton = new Button("Удалить");
        ButtonStyles.applyDangerStyle(deleteButton);
        deleteButton.setOnAction(e -> deleteSelectedSession());

        Button refreshButton = new Button("Обновить");
        ButtonStyles.applyNeutralStyle(refreshButton);
        refreshButton.setOnAction(e -> loadData());

        buttonBox.getChildren().addAll(addButton, editButton, deleteButton, refreshButton);

        // Таблица сеансов
        sessionsTable = new TableView<>();
        sessionsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Session, String> movieColumn = new TableColumn<>("Фильм");
        movieColumn.setCellValueFactory(data -> {
            Movie movie = data.getValue().getMovie();
            return new javafx.beans.property.SimpleStringProperty(
                    movie != null ? movie.getTitle() : "Н/Д");
        });
        movieColumn.setMinWidth(200);

        TableColumn<Session, String> hallColumn = new TableColumn<>("Зал");
        hallColumn.setCellValueFactory(data -> {
            Hall hall = data.getValue().getHall();
            return new javafx.beans.property.SimpleStringProperty(
                    hall != null ? hall.getName() : "Н/Д");
        });
        hallColumn.setMinWidth(150);

        TableColumn<Session, String> startColumn = new TableColumn<>("Начало");
        startColumn.setCellValueFactory(data -> {
            LocalDateTime start = data.getValue().getStartTime();
            String formatted = start != null ? start.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) : "Н/Д";
            return new javafx.beans.property.SimpleStringProperty(formatted);
        });
        startColumn.setMinWidth(150);

        TableColumn<Session, String> endColumn = new TableColumn<>("Окончание");
        endColumn.setCellValueFactory(data -> {
            LocalDateTime end = data.getValue().getEndTime();
            String formatted = end != null ? end.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) : "Н/Д";
            return new javafx.beans.property.SimpleStringProperty(formatted);
        });
        endColumn.setMinWidth(150);

        TableColumn<Session, String> priceColumn = new TableColumn<>("Цена");
        priceColumn.setCellValueFactory(data -> {
            BigDecimal price = data.getValue().getTicketPrice();
            return new javafx.beans.property.SimpleStringProperty(
                    price != null ? price + " руб." : "Н/Д");
        });
        priceColumn.setMinWidth(100);

        sessionsTable.getColumns().addAll(movieColumn, hallColumn, startColumn, endColumn, priceColumn);

        VBox.setVgrow(sessionsTable, Priority.ALWAYS);

        // Статус бар
        statusLabel = new Label("Готов");
        statusLabel.setStyle("-fx-text-fill: #b5bac1;");

        content.getChildren().addAll(titleLabel, buttonBox, sessionsTable, statusLabel);
        root.getChildren().add(content);
    }

    private void loadData() {
        statusLabel.setText("Загрузка данных...");

        Thread loadThread = new Thread(() -> {
            try {
                allMovies = apiService.getAllMovies();
                allHalls = apiService.getAllHalls();
                List<Session> sessions = apiService.getAllSessions();

                Platform.runLater(() -> {
                    sessionsTable.getItems().clear();
                    sessionsTable.getItems().addAll(sessions);
                    statusLabel.setText("Загружено сеансов: " + sessions.size());
                });

            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка загрузки");
                    showErrorAlert("Ошибка загрузки данных", ex.getBestErrorMessage());
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка загрузки");
                    showErrorAlert("Ошибка загрузки данных", ex.getMessage());
                });
            }
        });
        loadThread.setDaemon(true);
        loadThread.start();
    }

    private void showAddDialog() {
        if (allMovies == null || allMovies.isEmpty()) {
            showErrorAlert("Ошибка", "Сначала добавьте фильмы");
            return;
        }
        if (allHalls == null || allHalls.isEmpty()) {
            showErrorAlert("Ошибка", "Сначала добавьте залы");
            return;
        }

        Dialog<SessionData> dialog = new Dialog<>();
        dialog.setTitle("Создать сеанс");
        dialog.setHeaderText("Создание нового сеанса");

        ButtonType createButtonType = new ButtonType("Создать", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ComboBox<Movie> movieCombo = new ComboBox<>();
        movieCombo.getItems().addAll(allMovies);
        movieCombo.setPromptText("Выберите фильм");
        movieCombo.setConverter(new javafx.util.StringConverter<Movie>() {
            @Override
            public String toString(Movie movie) {
                return movie != null ? movie.getTitle() : "";
            }

            @Override
            public Movie fromString(String string) {
                return null;
            }
        });

        ComboBox<Hall> hallCombo = new ComboBox<>();
        hallCombo.getItems().addAll(allHalls);
        hallCombo.setPromptText("Выберите зал");
        hallCombo.setConverter(new javafx.util.StringConverter<Hall>() {
            @Override
            public String toString(Hall hall) {
                return hall != null ? hall.getName() : "";
            }

            @Override
            public Hall fromString(String string) {
                return null;
            }
        });

        DatePicker datePicker = new DatePicker(LocalDate.now());

        TextField timeField = new TextField("19:00");
        timeField.setPromptText("HH:mm");

        TextField priceField = new TextField("300");
        priceField.setPromptText("Цена билета");

        grid.add(new Label("Фильм:"), 0, 0);
        grid.add(movieCombo, 1, 0);
        grid.add(new Label("Зал:"), 0, 1);
        grid.add(hallCombo, 1, 1);
        grid.add(new Label("Дата:"), 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(new Label("Время:"), 0, 3);
        grid.add(timeField, 1, 3);
        grid.add(new Label("Цена:"), 0, 4);
        grid.add(priceField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        Platform.runLater(movieCombo::requestFocus);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                try {
                    Movie movie = movieCombo.getValue();
                    Hall hall = hallCombo.getValue();
                    LocalDate date = datePicker.getValue();
                    String timeStr = timeField.getText().trim();
                    BigDecimal price = new BigDecimal(priceField.getText().trim());

                    if (movie == null || hall == null || date == null || timeStr.isEmpty()) {
                        throw new IllegalArgumentException("Все поля должны быть заполнены");
                    }

                    LocalTime time = LocalTime.parse(timeStr);
                    LocalDateTime startTime = LocalDateTime.of(date, time);

                    return new SessionData(hall.getId(), movie.getId(), startTime, price);

                } catch (Exception e) {
                    showErrorAlert("Ошибка ввода", e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<SessionData> result = dialog.showAndWait();
        result.ifPresent(this::createSession);
    }

    private void createSession(SessionData data) {
        Thread createThread = new Thread(() -> {
            try {
                apiService.createSession(
                        data.hallId,
                        data.movieId,
                        data.startTime,
                        data.ticketPrice);

                Platform.runLater(() -> {
                    statusLabel.setText("Сеанс создан");
                    loadData();
                });

            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка создания");
                    showErrorAlert("Ошибка создания сеанса", ex.getBestErrorMessage());
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка создания");
                    showErrorAlert("Ошибка создания сеанса", ex.getMessage());
                });
            }
        });
        createThread.setDaemon(true);
        createThread.start();
    }

    private void showEditDialog() {
        Session selected = sessionsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorAlert("Ошибка", "Выберите сеанс для редактирования");
            return;
        }

        if (allMovies == null || allHalls == null) {
            showErrorAlert("Ошибка", "Данные не загружены");
            return;
        }

        Dialog<SessionData> dialog = new Dialog<>();
        dialog.setTitle("Редактировать сеанс");
        dialog.setHeaderText("Редактирование сеанса");

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        ComboBox<Movie> movieCombo = new ComboBox<>();
        movieCombo.getItems().addAll(allMovies);
        movieCombo.setValue(selected.getMovie());
        movieCombo.setConverter(new javafx.util.StringConverter<Movie>() {
            @Override
            public String toString(Movie movie) {
                return movie != null ? movie.getTitle() : "";
            }

            @Override
            public Movie fromString(String string) {
                return null;
            }
        });

        ComboBox<Hall> hallCombo = new ComboBox<>();
        hallCombo.getItems().addAll(allHalls);
        hallCombo.setValue(selected.getHall());
        hallCombo.setConverter(new javafx.util.StringConverter<Hall>() {
            @Override
            public String toString(Hall hall) {
                return hall != null ? hall.getName() : "";
            }

            @Override
            public Hall fromString(String string) {
                return null;
            }
        });

        DatePicker datePicker = new DatePicker(selected.getStartTime().toLocalDate());
        TextField timeField = new TextField(
                selected.getStartTime().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        TextField priceField = new TextField(selected.getTicketPrice().toString());

        grid.add(new Label("Фильм:"), 0, 0);
        grid.add(movieCombo, 1, 0);
        grid.add(new Label("Зал:"), 0, 1);
        grid.add(hallCombo, 1, 1);
        grid.add(new Label("Дата:"), 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(new Label("Время:"), 0, 3);
        grid.add(timeField, 1, 3);
        grid.add(new Label("Цена:"), 0, 4);
        grid.add(priceField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    Movie movie = movieCombo.getValue();
                    Hall hall = hallCombo.getValue();
                    LocalDate date = datePicker.getValue();
                    String timeStr = timeField.getText().trim();
                    BigDecimal price = new BigDecimal(priceField.getText().trim());

                    if (movie == null || hall == null || date == null || timeStr.isEmpty()) {
                        throw new IllegalArgumentException("Все поля должны быть заполнены");
                    }

                    LocalTime time = LocalTime.parse(timeStr);
                    LocalDateTime startTime = LocalDateTime.of(date, time);

                    return new SessionData(selected.getId(), hall.getId(), movie.getId(), startTime, price);

                } catch (Exception e) {
                    showErrorAlert("Ошибка ввода", e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<SessionData> result = dialog.showAndWait();
        result.ifPresent(this::updateSession);
    }

    private void updateSession(SessionData data) {
        Thread updateThread = new Thread(() -> {
            try {
                Session updated = apiService.updateSession(
                        data.id,
                        data.hallId,
                        data.movieId,
                        data.startTime,
                        data.ticketPrice);

                Platform.runLater(() -> {
                    statusLabel.setText("Сеанс обновлён");
                    loadData();
                });

            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка обновления");
                    showErrorAlert("Ошибка обновления сеанса", ex.getBestErrorMessage());
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка обновления");
                    showErrorAlert("Ошибка обновления сеанса", ex.getMessage());
                });
            }
        });
        updateThread.setDaemon(true);
        updateThread.start();
    }

    private void deleteSelectedSession() {
        Session selected = sessionsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorAlert("Ошибка", "Выберите сеанс для удаления");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить сеанс?");
        confirm.setContentText("Сеанс будет удалён. Это действие нельзя отменить.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Thread deleteThread = new Thread(() -> {
                try {
                    apiService.deleteSession(selected.getId());

                    Platform.runLater(() -> {
                        statusLabel.setText("Сеанс удалён");
                        loadData();
                    });

                } catch (org.openjfx.api.exception.ApiException ex) {
                    Platform.runLater(() -> {
                        statusLabel.setText("Ошибка удаления");
                        showErrorAlert("Ошибка удаления сеанса", ex.getBestErrorMessage());
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        statusLabel.setText("Ошибка удаления");
                        showErrorAlert("Ошибка удаления сеанса", ex.getMessage());
                    });
                }
            });
            deleteThread.setDaemon(true);
            deleteThread.start();
        }
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Вспомогательный класс для передачи данных сеанса
    private static class SessionData {
        java.util.UUID id;
        java.util.UUID hallId;
        java.util.UUID movieId;
        LocalDateTime startTime;
        BigDecimal ticketPrice;

        public SessionData(java.util.UUID hallId, java.util.UUID movieId, LocalDateTime startTime,
                BigDecimal ticketPrice) {
            this.hallId = hallId;
            this.movieId = movieId;
            this.startTime = startTime;
            this.ticketPrice = ticketPrice;
        }

        public SessionData(java.util.UUID id, java.util.UUID hallId, java.util.UUID movieId, LocalDateTime startTime,
                BigDecimal ticketPrice) {
            this.id = id;
            this.hallId = hallId;
            this.movieId = movieId;
            this.startTime = startTime;
            this.ticketPrice = ticketPrice;
        }
    }
}
