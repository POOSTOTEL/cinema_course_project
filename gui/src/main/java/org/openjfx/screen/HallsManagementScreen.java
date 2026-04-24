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
import org.openjfx.util.ButtonStyles;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Экран управления залами (только для ADMIN)
 */
public class HallsManagementScreen {
    private final CinemaApiService apiService;
    private final VBox root;
    
    private TableView<Hall> hallsTable;
    private Label statusLabel;
    
    public HallsManagementScreen(CinemaApiService apiService) {
        this.apiService = apiService;
        this.root = new VBox();
        initializeContent();
        loadHalls();
    }
    
    public Parent getRoot() {
        return root;
    }
    
    private void initializeContent() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.TOP_CENTER);
        
        // Заголовок
        Label titleLabel = new Label("Управление залами кинотеатра");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        // Кнопки управления
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button addButton = new Button("Добавить зал");
        ButtonStyles.applyPrimaryStyle(addButton);
        addButton.setOnAction(e -> showAddDialog());
        
        Button editButton = new Button("Редактировать");
        ButtonStyles.applyNeutralStyle(editButton);
        editButton.setOnAction(e -> showEditDialog());
        
        Button deleteButton = new Button("Удалить");
        ButtonStyles.applyDangerStyle(deleteButton);
        deleteButton.setOnAction(e -> deleteSelectedHall());
        
        Button refreshButton = new Button("Обновить");
        ButtonStyles.applyNeutralStyle(refreshButton);
        refreshButton.setOnAction(e -> loadHalls());
        
        buttonBox.getChildren().addAll(addButton, editButton, deleteButton, refreshButton);
        
        // Таблица залов
        hallsTable = new TableView<>();
        hallsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        TableColumn<Hall, String> nameColumn = new TableColumn<>("Название");
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setMinWidth(200);
        
        TableColumn<Hall, Integer> rowsColumn = new TableColumn<>("Рядов");
        rowsColumn.setCellValueFactory(new PropertyValueFactory<>("rows"));
        rowsColumn.setMinWidth(100);
        
        TableColumn<Hall, Integer> seatsColumn = new TableColumn<>("Мест в ряду");
        seatsColumn.setCellValueFactory(new PropertyValueFactory<>("seatsPerRow"));
        seatsColumn.setMinWidth(120);
        
        TableColumn<Hall, Integer> totalColumn = new TableColumn<>("Всего мест");
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("totalSeats"));
        totalColumn.setMinWidth(120);
        
        hallsTable.getColumns().addAll(nameColumn, rowsColumn, seatsColumn, totalColumn);
        
        VBox.setVgrow(hallsTable, Priority.ALWAYS);
        
        // Статус бар
        statusLabel = new Label("Готов");
        statusLabel.setStyle("-fx-text-fill: #b5bac1;");
        
        content.getChildren().addAll(titleLabel, buttonBox, hallsTable, statusLabel);
        root.getChildren().add(content);
    }
    
    private void loadHalls() {
        statusLabel.setText("Загрузка залов...");
        
        Thread loadThread = new Thread(() -> {
            try {
                List<Hall> halls = apiService.getAllHalls();
                
                Platform.runLater(() -> {
                    hallsTable.getItems().clear();
                    hallsTable.getItems().addAll(halls);
                    statusLabel.setText("Загружено залов: " + halls.size());
                });
                
            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка загрузки");
                    showErrorAlert("Ошибка загрузки залов", ex.getBestErrorMessage());
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка загрузки");
                    showErrorAlert("Ошибка загрузки залов", ex.getMessage());
                });
            }
        });
        loadThread.setDaemon(true);
        loadThread.start();
    }
    
    private void showAddDialog() {
        Dialog<Hall> dialog = new Dialog<>();
        dialog.setTitle("Добавить зал");
        dialog.setHeaderText("Создание нового зала");
        
        ButtonType createButtonType = new ButtonType("Создать", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField nameField = new TextField();
        nameField.setPromptText("Название зала");
        
        TextField rowsField = new TextField();
        rowsField.setPromptText("Количество рядов");
        
        TextField seatsField = new TextField();
        seatsField.setPromptText("Мест в ряду");
        
        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Рядов:"), 0, 1);
        grid.add(rowsField, 1, 1);
        grid.add(new Label("Мест в ряду:"), 0, 2);
        grid.add(seatsField, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        
        Platform.runLater(nameField::requestFocus);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                try {
                    String name = nameField.getText().trim();
                    int rows = Integer.parseInt(rowsField.getText().trim());
                    int seats = Integer.parseInt(seatsField.getText().trim());
                    
                    if (name.isEmpty() || rows <= 0 || seats <= 0) {
                        throw new IllegalArgumentException("Все поля должны быть заполнены корректно");
                    }
                    
                    return new Hall(null, name, rows, seats);
                    
                } catch (NumberFormatException e) {
                    showErrorAlert("Ошибка ввода", "Количество рядов и мест должно быть числом");
                    return null;
                } catch (Exception e) {
                    showErrorAlert("Ошибка", e.getMessage());
                    return null;
                }
            }
            return null;
        });
        
        Optional<Hall> result = dialog.showAndWait();
        result.ifPresent(this::createHall);
    }
    
    private void createHall(Hall hallData) {
        Thread createThread = new Thread(() -> {
            try {
                Hall created = apiService.createHall(
                        hallData.getName(),
                        hallData.getRows(),
                        hallData.getSeatsPerRow());
                
                Platform.runLater(() -> {
                    statusLabel.setText("Зал создан: " + created.getName());
                    loadHalls();
                });
                
            } catch (Exception ex) {
                ex.printStackTrace(); // Для отладки
                Platform.runLater(() -> {
                    String errorMsg = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
                    statusLabel.setText("Ошибка создания: " + errorMsg);
                    
                    // Показываем полный стек ошибки для отладки
                    StringBuilder fullError = new StringBuilder("Не удалось создать зал:\n\n");
                    fullError.append(errorMsg);
                    if (ex.getCause() != null) {
                        fullError.append("\n\nПричина: ").append(ex.getCause().getMessage());
                    }
                    
                    showErrorAlert("Ошибка создания зала", fullError.toString());
                });
            }
        });
        createThread.setDaemon(true);
        createThread.start();
    }
    
    private void showEditDialog() {
        Hall selected = hallsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorAlert("Ошибка", "Выберите зал для редактирования");
            return;
        }
        
        Dialog<Hall> dialog = new Dialog<>();
        dialog.setTitle("Редактировать зал");
        dialog.setHeaderText("Редактирование зала: " + selected.getName());
        
        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));
        
        TextField nameField = new TextField(selected.getName());
        TextField rowsField = new TextField(String.valueOf(selected.getRows()));
        TextField seatsField = new TextField(String.valueOf(selected.getSeatsPerRow()));
        
        grid.add(new Label("Название:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Рядов:"), 0, 1);
        grid.add(rowsField, 1, 1);
        grid.add(new Label("Мест в ряду:"), 0, 2);
        grid.add(seatsField, 1, 2);
        
        dialog.getDialogPane().setContent(grid);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String name = nameField.getText().trim();
                    int rows = Integer.parseInt(rowsField.getText().trim());
                    int seats = Integer.parseInt(seatsField.getText().trim());
                    
                    if (name.isEmpty() || rows <= 0 || seats <= 0) {
                        throw new IllegalArgumentException("Все поля должны быть заполнены корректно");
                    }
                    
                    Hall updated = new Hall(selected.getId(), name, rows, seats);
                    return updated;
                    
                } catch (NumberFormatException e) {
                    showErrorAlert("Ошибка ввода", "Количество рядов и мест должно быть числом");
                    return null;
                } catch (Exception e) {
                    showErrorAlert("Ошибка", e.getMessage());
                    return null;
                }
            }
            return null;
        });
        
        Optional<Hall> result = dialog.showAndWait();
        result.ifPresent(hall -> updateHall(hall));
    }
    
    private void updateHall(Hall hall) {
        Thread updateThread = new Thread(() -> {
            try {
                Hall updated = apiService.updateHall(
                        hall.getId(),
                        hall.getName(),
                        hall.getRows(),
                        hall.getSeatsPerRow());
                
                Platform.runLater(() -> {
                    statusLabel.setText("Зал обновлён: " + updated.getName());
                    loadHalls();
                });
                
            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка обновления");
                    showErrorAlert("Ошибка обновления зала", ex.getBestErrorMessage());
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    statusLabel.setText("Ошибка обновления");
                    showErrorAlert("Ошибка обновления зала", ex.getMessage());
                });
            }
        });
        updateThread.setDaemon(true);
        updateThread.start();
    }
    
    private void deleteSelectedHall() {
        Hall selected = hallsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorAlert("Ошибка", "Выберите зал для удаления");
            return;
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить зал?");
        confirm.setContentText("Зал \"" + selected.getName() + "\" будет удалён. Это действие нельзя отменить.");
        
        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Thread deleteThread = new Thread(() -> {
                try {
                    apiService.deleteHall(selected.getId());
                    
                    Platform.runLater(() -> {
                        statusLabel.setText("Зал удалён: " + selected.getName());
                        loadHalls();
                    });
                    
                } catch (org.openjfx.api.exception.ApiException ex) {
                    Platform.runLater(() -> {
                        statusLabel.setText("Ошибка удаления");
                        showErrorAlert("Ошибка удаления зала", ex.getBestErrorMessage());
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        statusLabel.setText("Ошибка удаления");
                        showErrorAlert("Ошибка удаления зала", ex.getMessage());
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

