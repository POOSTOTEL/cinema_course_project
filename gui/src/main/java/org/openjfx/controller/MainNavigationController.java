package org.openjfx.controller;

import javafx.scene.Scene;
import javafx.stage.Stage;
import org.openjfx.api.CinemaApiService;
import org.openjfx.model.User;
import org.openjfx.screen.*;

/**
 * MainNavigationController - центральный контроллер навигации (MVC Pattern)
 * 
 * Управляет переходами между всеми экранами приложения:
 * - Смена Scene в primaryStage
 * - Хранение состояния (currentUser)
 * - Единственный экземпляр apiService для всего приложения
 * 
 * Все Screen классы получают ссылку на этот контроллер для навигации
 */
public class MainNavigationController {
    private final Stage primaryStage;
    private final CinemaApiService apiService;
    private User currentUser;

    public MainNavigationController(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.apiService = new CinemaApiService();
    }

    // ===== ОСНОВНАЯ НАВИГАЦИЯ =====

    /**
     * Показать экран авторизации
     */
    public void showLogin() {
        LoginScreen screen = new LoginScreen(this, apiService);
        showScreen(screen.getRoot(), "Авторизация - Кинотеатр");
    }
    
    /**
     * Навигация на главный экран с sidebar (для LoginScreen)
     */
    public void navigateToMainWithSidebar(User user) {
        showMainScreen(user);
    }
    
    /**
     * Показать экран авторизации (алиас для совместимости)
     */
    public void showLoginScreen() {
        showLogin();
    }

    /**
     * Показать экран регистрации
     */
    public void showRegistration() {
        RegistrationScreen screen = new RegistrationScreen(this, apiService);
        showScreen(screen.getRoot(), "Регистрация - Кинотеатр");
    }

    /**
     * Показать главный экран после успешной авторизации
     */
    public void showMainScreen(User user) {
        this.currentUser = user;
        
        // Преобразуем model.User в dto.UserDto для нового экрана
        org.openjfx.dto.UserDto userDto = convertToUserDto(user);
        
        // Используем новый экран с sidebar
        MainScreenWithSidebar screen = new MainScreenWithSidebar(userDto, apiService, this);
        showScreen(screen.getRoot(), "Кинотеатр - Главная");
    }
    
    /**
     * Преобразование model.User в dto.UserDto
     */
    private org.openjfx.dto.UserDto convertToUserDto(User user) {
        org.openjfx.dto.UserDto dto = new org.openjfx.dto.UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        // Преобразуем model.Role в dto.Role
        if (user.getRole() != null) {
            dto.setRole(org.openjfx.dto.Role.valueOf(user.getRole().toString().toUpperCase()));
        }
        return dto;
    }

    // ===== ФУНКЦИИ ДЛЯ АДМИНИСТРАТОРОВ =====

    /**
     * Управление услугами
     */
    public void showMoviesManagement() {
        MoviesManagementScreen screen = new MoviesManagementScreen(this, apiService);
        showScreen(screen.getRoot(), "Управление услугами");
    }

    /**
     * Управление пользователями системы
     */
    public void showUsersManagement() {
        UsersManagementScreen screen = new UsersManagementScreen(this, apiService);
        showScreen(screen.getRoot(), "Управление пользователями");
    }

    /**
     * Управление сеансами
     */
    public void showSessionsManagement() {
        SessionsManagementScreen screen = new SessionsManagementScreen(apiService);
        showScreen(screen.getRoot(), "Управление сеансами");
    }

    /**
     * Продажа билетов
     */
    public void showTicketSales() {
        TicketSalesScreen screen = new TicketSalesScreen(apiService);
        showScreen(screen.getRoot(), "Продажа билетов");
    }

    /**
     * Управление билетами
     */
    public void showTicketsManagement() {
        TicketsManagementScreen screen = new TicketsManagementScreen(apiService);
        showScreen(screen.getRoot(), "Управление билетами");
    }

    /**
     * Управление залами
     */
    public void showHallsManagement() {
        HallsManagementScreen screen = new HallsManagementScreen(apiService);
        showScreen(screen.getRoot(), "Управление залами");
    }

    // ===== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ =====

    /**
     * Универсальный метод для показа экрана
     */
    private void showScreen(javafx.scene.Parent root, String title) {
        Scene scene = new Scene(root, 1400, 800);

        // Добавляем стили если они есть
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());
        } catch (Exception e) {
            // Игнорируем ошибку если файл стилей не найден
        }

        primaryStage.setScene(scene);
        primaryStage.setTitle(title);

        if (!primaryStage.isShowing()) {
            primaryStage.show();
        }
    }

    /**
     * Возврат на главный экран
     */
    public void goHome() {
        if (currentUser != null) {
            showMainScreen(currentUser);
        } else {
            showLogin();
        }
    }

    /**
     * Получить текущего пользователя
     */
    public User getCurrentUser() {
        return currentUser;
    }

    /**
     * Получить API сервис
     */
    public CinemaApiService getApiService() {
        return apiService;
    }

    /**
     * Профиль специалиста
     */
    public void showMyProfile() {
        MyProfileScreen screen = new MyProfileScreen(this, currentUser);
        showScreen(screen.getRoot(), "Мой профиль - " + currentUser.getFullName());
    }
}
