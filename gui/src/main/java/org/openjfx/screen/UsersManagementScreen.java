package org.openjfx.screen;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import org.openjfx.api.CinemaApiService;
import org.openjfx.api.exception.ApiException;
import org.openjfx.controller.MainNavigationController;
import org.openjfx.model.Role;
import org.openjfx.model.User;
import org.openjfx.util.ButtonStyles;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Экран управления пользователями (только для ADMIN)
 */
public class UsersManagementScreen {
    private final MainNavigationController navigationController;
    private final CinemaApiService apiService;
    private final VBox root;

    private TableView<User> usersTable;
    private Label statusLabel;

    public UsersManagementScreen(MainNavigationController navigationController, CinemaApiService apiService) {
        this.navigationController = navigationController;
        this.apiService = apiService;
        this.root = new VBox();
        initializeContent();
        loadUsers();
    }

    public Parent getRoot() {
        return root;
    }

    private void initializeContent() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.TOP_CENTER);

        // Заголовок
        Label titleLabel = new Label("Управление пользователями");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        // Кнопки управления
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);

        Button addButton = new Button("Добавить пользователя");
        ButtonStyles.applyPrimaryStyle(addButton);
        addButton.setOnAction(e -> showAddDialog());

        Button editButton = new Button("Редактировать");
        ButtonStyles.applyNeutralStyle(editButton);
        editButton.setOnAction(e -> showEditDialog());

        Button changePasswordButton = new Button("Сменить пароль");
        ButtonStyles.applyNeutralStyle(changePasswordButton);
        changePasswordButton.setOnAction(e -> showChangePasswordDialog());

        Button deleteButton = new Button("Удалить");
        ButtonStyles.applyDangerStyle(deleteButton);
        deleteButton.setOnAction(e -> deleteSelectedUser());

        Button refreshButton = new Button("Обновить");
        ButtonStyles.applyNeutralStyle(refreshButton);
        refreshButton.setOnAction(e -> loadUsers());

        buttonBox.getChildren().addAll(addButton, editButton, changePasswordButton, deleteButton, refreshButton);

        // Таблица пользователей
        usersTable = new TableView<>();
        usersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<User, String> usernameColumn = new TableColumn<>("Логин");
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        usernameColumn.setMinWidth(150);

        TableColumn<User, String> fullNameColumn = new TableColumn<>("ФИО");
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        fullNameColumn.setMinWidth(200);

        TableColumn<User, String> roleColumn = new TableColumn<>("Роль");
        roleColumn.setCellValueFactory(data -> {
            Role role = data.getValue().getRole();
            String displayName = getRoleDisplayName(role);
            return new javafx.beans.property.SimpleStringProperty(displayName);
        });
        roleColumn.setMinWidth(120);

        TableColumn<User, String> emailColumn = new TableColumn<>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailColumn.setMinWidth(180);

        TableColumn<User, String> phoneColumn = new TableColumn<>("Телефон");
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneColumn.setMinWidth(120);

        usersTable.getColumns().addAll(usernameColumn, fullNameColumn, roleColumn, emailColumn, phoneColumn);

        VBox.setVgrow(usersTable, Priority.ALWAYS);

        // Статус бар
        statusLabel = new Label("Готов");
        statusLabel.setStyle("-fx-text-fill: #b5bac1;");

        content.getChildren().addAll(titleLabel, buttonBox, usersTable, statusLabel);
        root.getChildren().add(content);
    }

    private String getRoleDisplayName(Role role) {
        if (role == null)
            return "Н/Д";
        switch (role) {
            case ADMIN:
                return "Администратор";
            case CLIENT:
                return "Клиент";
            case CASHIER:
                return "Кассир";
            default:
                return role.toString();
        }
    }

    private void loadUsers() {
        statusLabel.setText("Загрузка пользователей...");

        Thread loadThread = new Thread(() -> {
            try {
                List<User> users = apiService.getAllUsers();

                Platform.runLater(() -> {
                    usersTable.getItems().clear();
                    usersTable.getItems().addAll(users);
                    statusLabel.setText("Загружено пользователей: " + users.size());
                });

            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getBestErrorMessage();
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка загрузки пользователей", errorMsg);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getMessage() != null ? ex.getMessage() : "Неизвестная ошибка";
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка загрузки пользователей", errorMsg);
                });
            }
        });
        loadThread.setDaemon(true);
        loadThread.start();
    }

    private void showAddDialog() {
        Dialog<UserData> dialog = new Dialog<>();
        dialog.setTitle("Добавить пользователя");
        dialog.setHeaderText("Создание нового пользователя");

        ButtonType createButtonType = new ButtonType("Создать", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(createButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField usernameField = new TextField();
        usernameField.setPromptText("Логин");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Пароль");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("ФИО");

        ComboBox<Role> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll(Role.values());
        roleCombo.setPromptText("Выберите роль");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Телефон");

        grid.add(new Label("Логин:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Пароль:"), 0, 1);
        grid.add(passwordField, 1, 1);
        grid.add(new Label("ФИО:"), 0, 2);
        grid.add(fullNameField, 1, 2);
        grid.add(new Label("Роль:"), 0, 3);
        grid.add(roleCombo, 1, 3);
        grid.add(new Label("Email:"), 0, 4);
        grid.add(emailField, 1, 4);
        grid.add(new Label("Телефон:"), 0, 5);
        grid.add(phoneField, 1, 5);

        dialog.getDialogPane().setContent(grid);

        Platform.runLater(usernameField::requestFocus);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == createButtonType) {
                try {
                    String username = usernameField.getText().trim();
                    String password = passwordField.getText();
                    String fullName = fullNameField.getText().trim();
                    Role role = roleCombo.getValue();
                    String email = emailField.getText().trim();
                    String phone = phoneField.getText().trim();

                    if (username.isEmpty() || password.isEmpty() || fullName.isEmpty() || role == null) {
                        throw new IllegalArgumentException("Обязательные поля: логин, пароль, ФИО, роль");
                    }

                    return new UserData(username, password, fullName, role.toString(), email, phone);

                } catch (Exception e) {
                    showErrorAlert("Ошибка ввода", e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<UserData> result = dialog.showAndWait();
        result.ifPresent(this::createUser);
    }

    private void createUser(UserData userData) {
        Thread createThread = new Thread(() -> {
            try {
                User created = apiService.createUser(
                        userData.username,
                        userData.password,
                        userData.role,
                        userData.fullName,
                        userData.email,
                        userData.phone);

                Platform.runLater(() -> {
                    statusLabel.setText("Пользователь создан: " + created.getUsername());
                    loadUsers();
                });

            } catch (ApiException ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getBestErrorMessage();
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка создания пользователя", errorMsg);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getMessage() != null ? ex.getMessage() : "Неизвестная ошибка";
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка создания пользователя", errorMsg);
                });
            }
        });
        createThread.setDaemon(true);
        createThread.start();
    }

    private void showEditDialog() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorAlert("Ошибка", "Выберите пользователя для редактирования");
            return;
        }

        Dialog<UserData> dialog = new Dialog<>();
        dialog.setTitle("Редактировать пользователя");
        dialog.setHeaderText("Редактирование: " + selected.getUsername());

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField fullNameField = new TextField(selected.getFullName());
        TextField emailField = new TextField(selected.getEmail() != null ? selected.getEmail() : "");
        TextField phoneField = new TextField(selected.getPhone() != null ? selected.getPhone() : "");

        grid.add(new Label("ФИО:"), 0, 0);
        grid.add(fullNameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Телефон:"), 0, 2);
        grid.add(phoneField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String fullName = fullNameField.getText().trim();
                    String email = emailField.getText().trim();
                    String phone = phoneField.getText().trim();

                    if (fullName.isEmpty()) {
                        throw new IllegalArgumentException("ФИО не может быть пустым");
                    }

                    return new UserData(selected.getId(), fullName, email, phone);

                } catch (Exception e) {
                    showErrorAlert("Ошибка ввода", e.getMessage());
                    return null;
                }
            }
            return null;
        });

        Optional<UserData> result = dialog.showAndWait();
        result.ifPresent(this::updateUser);
    }

    private void updateUser(UserData userData) {
        Thread updateThread = new Thread(() -> {
            try {
                User updated = apiService.updateUser(
                        userData.id,
                        userData.fullName,
                        userData.email,
                        userData.phone);

                Platform.runLater(() -> {
                    statusLabel.setText("Пользователь обновлён: " + updated.getUsername());
                    loadUsers();
                });

            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getBestErrorMessage();
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка обновления пользователя", errorMsg);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getMessage() != null ? ex.getMessage() : "Неизвестная ошибка";
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка обновления пользователя", errorMsg);
                });
            }
        });
        updateThread.setDaemon(true);
        updateThread.start();
    }

    private void showChangePasswordDialog() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorAlert("Ошибка", "Выберите пользователя");
            return;
        }

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Смена пароля");
        dialog.setHeaderText("Смена пароля для: " + selected.getUsername());

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Новый пароль");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Подтвердите пароль");

        grid.add(new Label("Новый пароль:"), 0, 0);
        grid.add(newPasswordField, 1, 0);
        grid.add(new Label("Подтверждение:"), 0, 1);
        grid.add(confirmPasswordField, 1, 1);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                String newPassword = newPasswordField.getText();
                String confirm = confirmPasswordField.getText();

                if (newPassword.isEmpty()) {
                    showErrorAlert("Ошибка", "Пароль не может быть пустым");
                    return null;
                }

                if (!newPassword.equals(confirm)) {
                    showErrorAlert("Ошибка", "Пароли не совпадают");
                    return null;
                }

                return newPassword;
            }
            return null;
        });

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(newPassword -> changePassword(selected.getId(), newPassword));
    }

    private void changePassword(UUID userId, String newPassword) {
        Thread changeThread = new Thread(() -> {
            try {
                apiService.changeUserPassword(userId, newPassword);

                Platform.runLater(() -> {
                    statusLabel.setText("Пароль успешно изменён");
                    Alert info = new Alert(Alert.AlertType.INFORMATION);
                    info.setTitle("Успех");
                    info.setHeaderText(null);
                    info.setContentText("Пароль успешно изменён");
                    info.showAndWait();
                });

            } catch (org.openjfx.api.exception.ApiException ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getBestErrorMessage();
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка смены пароля", errorMsg);
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    String errorMsg = ex.getMessage() != null ? ex.getMessage() : "Неизвестная ошибка";
                    statusLabel.setText("Ошибка: " + errorMsg);
                    showErrorAlert("Ошибка смены пароля", errorMsg);
                });
            }
        });
        changeThread.setDaemon(true);
        changeThread.start();
    }

    private void deleteSelectedUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showErrorAlert("Ошибка", "Выберите пользователя для удаления");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Подтверждение");
        confirm.setHeaderText("Удалить пользователя?");
        confirm.setContentText(
                "Пользователь \"" + selected.getUsername() + "\" будет удалён. Это действие нельзя отменить.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Thread deleteThread = new Thread(() -> {
                try {
                    apiService.deleteUser(selected.getId());

                    Platform.runLater(() -> {
                        statusLabel.setText("Пользователь удалён: " + selected.getUsername());
                        loadUsers();
                    });

                } catch (org.openjfx.api.exception.ApiException ex) {
                    Platform.runLater(() -> {
                        String errorMsg = ex.getBestErrorMessage();
                        statusLabel.setText("Ошибка: " + errorMsg);
                        showErrorAlert("Ошибка удаления пользователя", errorMsg);
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> {
                        String errorMsg = ex.getMessage() != null ? ex.getMessage() : "Неизвестная ошибка";
                        statusLabel.setText("Ошибка: " + errorMsg);
                        showErrorAlert("Ошибка удаления пользователя", errorMsg);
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

    // Вспомогательный класс для передачи данных пользователя
    private static class UserData {
        UUID id;
        String username;
        String password;
        String fullName;
        String role;
        String email;
        String phone;

        // Для создания
        public UserData(String username, String password, String fullName, String role, String email, String phone) {
            this.username = username;
            this.password = password;
            this.fullName = fullName;
            this.role = role;
            this.email = email;
            this.phone = phone;
        }

        // Для редактирования
        public UserData(UUID id, String fullName, String email, String phone) {
            this.id = id;
            this.fullName = fullName;
            this.email = email;
            this.phone = phone;
        }
    }
}
