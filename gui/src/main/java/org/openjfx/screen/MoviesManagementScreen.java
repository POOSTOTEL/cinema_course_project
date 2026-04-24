package org.openjfx.screen;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import org.openjfx.api.CinemaApiService;
import org.openjfx.controller.MainNavigationController;
import org.openjfx.model.Movie;
import org.openjfx.util.ButtonStyles;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Экран управления фильмами (для ADMIN, MANAGER)
 */
public class MoviesManagementScreen {
    private final MainNavigationController navigationController;
    private final CinemaApiService apiService;
    private final VBox root;
    
    private TableView<Movie> moviesTable;
    private Label statusLabel;
    
    public MoviesManagementScreen(MainNavigationController navigationController, CinemaApiService apiService) {
        this.navigationController = navigationController;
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
        
        // Заголовок
        Label titleLabel = new Label("Управление фильмами");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        // Кнопки управления
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button addButton = new Button("Добавить фильм");
        ButtonStyles.applyPrimaryStyle(addButton);
        addButton.setOnAction(e -> showAddDialog());
        
        Button editButton = new Button("Редактировать");
        ButtonStyles.applyNeutralStyle(editButton);
        editButton.setOnAction(e -> showEditDialog());
        
        Button deleteButton = new Button("Удалить");
        ButtonStyles.applyDangerStyle(deleteButton);
        deleteButton.setOnAction(e -> deleteSelectedMovie());
        
        Button refreshButton = new Button("Обновить");
        ButtonStyles.applyNeutralStyle(refreshButton);
        refreshButton.setOnAction(e -> loadMovies());
        
        buttonBox.getChildren().addAll(addButton, editButton, deleteButton, refreshButton);
        
        // Таблица фильмов
        moviesTable = new TableView<>();
        moviesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Movie, String> titleColumn = new TableColumn<>("Название");
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleColumn.setMinWidth(300);
        
        TableColumn<Movie, Integer> durationColumn = new TableColumn<>("Длительность (мин)");
        durationColumn.setCellValueFactory(new PropertyValueFactory<>("duration"));
        durationColumn.setMinWidth(150);
        
        moviesTable.getColumns().addAll(titleColumn, durationColumn);
        
        VBox.setVgrow(moviesTable, Priority.ALWAYS);
        
        // Статус бар
        statusLabel = new Label("Готов");
        statusLabel.setStyle("-fx-text-fill: #b5bac1;");
        
        content.getChildren().addAll(titleLabel, buttonBox, moviesTable, statusLabel);
        root.getChildren().add(content);
    }
    
    private void loadMovies() {
        statusLabel.setText("Загрузка фильмов...");
        
        Thread loadThread = new Thread(() -> {
            try {
                List<Movie> movies = apiService.getAllMovies();
                
                Platform.runLater(() -> {
                    moviesTable.getItems().clear();
                    moviesTable.getItems().addAll(movies);
                    statusLabel.setText("Загружено фильмов: " + movies.size());
                });
                
            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка загрузки");
                    showErrorAlert("Ошибка загрузки фильмов", ex.getBestErrorMessage());
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка загрузки");
                    showErrorAlert("Ошибка загрузки фильмов", ex.getMessage());
                });
            }
        });
        loadThread.setDaemon(true);
        loadThread.start();
    }
    
    private void showAddDialog() {
        Dialog<Movie> dialog = new Dialog<>();
        dialog.setTitle("Добавить фильм");
        dialog.setHeaderText("Создание нового фильма");
        
        ButtonType createButtonType = new ButtonType("Создать", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField titleField = new TextField();
        titleField.setPromptText("Название фильма");
        
        TextField durationField = new TextField();
        durationField.setPromptText("Длительность в минутах");
        
        grid.add(new Label("Название:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Длительность (мин):"), 0, 1);
        grid.add(durationField, 1, 1);
        
        dialog.getDialogPane().setContent(grid);
        
        Platform.runLater(titleField::requestFocus);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                try {
                    String title = titleField.getText().trim();
                    int duration = Integer.parseInt(durationField.getText().trim());
                    
                    if (title.isEmpty() || duration <= 0) {
                        throw new IllegalArgumentException("Все поля должны быть заполнены корректно");
                    }
                    
                    return new Movie(null, title, duration);
                    
                } catch (NumberFormatException e) {
                    showErrorAlert("Ошибка ввода", "Длительность должна быть числом");
                    return null;
                } catch (Exception e) {
                    showErrorAlert("Ошибка", e.getMessage());
                    return null;
                }
            }
            return null;
        });
        
        Optional<Movie> result = dialog.showAndWait();
        result.ifPresent(this::createMovie);
    }
    
    private void createMovie(Movie movieData) {
        Thread createThread = new Thread(() -> {
            try {
                Movie created = apiService.createMovie(
                        movieData.getTitle(),
                        movieData.getDuration());
                
                Platform.runLater(() -> {
                    statusLabel.setText("Фильм создан: " + created.getTitle());
                    loadMovies();
                });
                
            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка создания");
                    showErrorAlert("Ошибка создания фильма", ex.getBestErrorMessage());
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка создания");
                    showErrorAlert("Ошибка создания фильма", ex.getMessage());
                });
            }
        });
        createThread.setDaemon(true);
        createThread.start();
    }
    
    private void showEditDialog() {
        Movie selected = moviesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorAlert("Ошибка", "Выберите фильм для редактирования");
            return;
        }
        
        Dialog<Movie> dialog = new Dialog<>();
        dialog.setTitle("Редактировать фильм");
        dialog.setHeaderText("Редактирование фильма: " + selected.getTitle());
        
        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField titleField = new TextField(selected.getTitle());
        TextField durationField = new TextField(String.valueOf(selected.getDuration()));
        
        grid.add(new Label("Название:"), 0, 0);
        grid.add(titleField, 1, 0);
        grid.add(new Label("Длительность (мин):"), 0, 1);
        grid.add(durationField, 1, 1);
        
        dialog.getDialogPane().setContent(grid);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String title = titleField.getText().trim();
                    int duration = Integer.parseInt(durationField.getText().trim());
                    
                    if (title.isEmpty() || duration <= 0) {
                        throw new IllegalArgumentException("Все поля должны быть заполнены корректно");
                    }
                    
                    Movie updated = new Movie(selected.getId(), title, duration);
                    return updated;
                    
                } catch (NumberFormatException e) {
                    showErrorAlert("Ошибка ввода", "Длительность должна быть числом");
                    return null;
                } catch (Exception e) {
                    showErrorAlert("Ошибка", e.getMessage());
                    return null;
                }
            }
            return null;
        });
        
        Optional<Movie> result = dialog.showAndWait();
        result.ifPresent(this::updateMovie);
    }
    
    private void updateMovie(Movie movie) {
        Thread updateThread = new Thread(() -> {
            try {
                Movie updated = apiService.updateMovie(
                        movie.getId(),
                        movie.getTitle(),
                        movie.getDuration());
                
                Platform.runLater(() -> {
                    statusLabel.setText("Фильм обновлён: " + updated.getTitle());
                    loadMovies();
                });
                
            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка обновления");
                    showErrorAlert("Ошибка обновления фильма", ex.getBestErrorMessage());
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка обновления");
                    showErrorAlert("Ошибка обновления фильма", ex.getMessage());
                });
            }
        });
        updateThread.setDaemon(true);
        updateThread.start();
    }
    
    private void deleteSelectedMovie() {
        Movie selected = moviesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorAlert("Ошибка", "Выберите фильм для удаления");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить фильм?");
        confirm.setContentText("Фильм \"" + selected.getTitle() + "\" будет удалён. Это действие нельзя отменить.");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Thread deleteThread = new Thread(() -> {
                try {
                    apiService.deleteMovie(selected.getId());
                    
                    Platform.runLater(() -> {
                        statusLabel.setText("Фильм удалён: " + selected.getTitle());
                        loadMovies();
                    });
                    
                } catch (org.openjfx.api.exception.ApiException ex) {
                    Platform.runLater(() -> {
                        statusLabel.setText("Ошибка удаления");
                        showErrorAlert("Ошибка удаления фильма", ex.getBestErrorMessage());
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        statusLabel.setText("Ошибка удаления");
                        showErrorAlert("Ошибка удаления фильма", ex.getMessage());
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
}
