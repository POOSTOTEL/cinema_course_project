package org.openjfx.screen;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.openjfx.api.CinemaApiService;
import org.openjfx.controller.MainNavigationController;
import org.openjfx.dto.UserDto;
import org.openjfx.util.ButtonStyles;

/**
 * Главный экран приложения с sidebar навигацией
 */
public class MainScreenWithSidebar extends BaseScreen {

    private final CinemaApiService apiService;
    private final MainNavigationController navigationController;

    public MainScreenWithSidebar(UserDto currentUser,
                                  CinemaApiService apiService,
                                  MainNavigationController navigationController) {
        super(currentUser);
        this.apiService = apiService;
        this.navigationController = navigationController;
    }

    @Override
    protected void initializeMenu() {
        Button homeBtn = layout.addMenuItem("home", "Главная", "🏠");
        homeBtn.setOnAction(e -> { layout.setActiveMenuItem("home"); loadHomePage(); });

        layout.addMenuSeparator();

        if (hasRole("ADMIN")) {
            Button dashboardBtn = layout.addMenuItem("dashboard", "Аналитика", "📊");
            dashboardBtn.setOnAction(e -> { layout.setActiveMenuItem("dashboard"); loadAdminDashboard(); });

            Button moviesBtn = layout.addMenuItem("movies", "Фильмы", "🎬");
            moviesBtn.setOnAction(e -> { layout.setActiveMenuItem("movies"); loadMoviesPage(); });

            Button hallsBtn = layout.addMenuItem("halls", "Залы", "🏛");
            hallsBtn.setOnAction(e -> { layout.setActiveMenuItem("halls"); loadHallsPage(); });

            Button sessionsBtn = layout.addMenuItem("sessions", "Сеансы", "📅");
            sessionsBtn.setOnAction(e -> { layout.setActiveMenuItem("sessions"); loadSessionsPage(); });

            Button ticketsBtn = layout.addMenuItem("tickets", "Продажа билетов", "🎟");
            ticketsBtn.setOnAction(e -> { layout.setActiveMenuItem("tickets"); loadTicketsPage(); });

            Button manageTicketsBtn = layout.addMenuItem("manage-tickets", "Билеты", "📋");
            manageTicketsBtn.setOnAction(e -> { layout.setActiveMenuItem("manage-tickets"); loadManageTicketsPage(); });

            layout.addMenuSeparator();

            Button usersBtn = layout.addMenuItem("users", "Пользователи", "👥");
            usersBtn.setOnAction(e -> { layout.setActiveMenuItem("users"); loadUsersPage(); });
        }

        if (hasRole("CASHIER")) {
            Button shiftBtn = layout.addMenuItem("shift", "За смену", "📊");
            shiftBtn.setOnAction(e -> { layout.setActiveMenuItem("shift"); loadCashierDashboard(); });

            Button ticketsBtn = layout.addMenuItem("tickets", "Продажа", "🎟");
            ticketsBtn.setOnAction(e -> { layout.setActiveMenuItem("tickets"); loadTicketsPage(); });

            Button manageTicketsBtn = layout.addMenuItem("manage-tickets", "Билеты", "📋");
            manageTicketsBtn.setOnAction(e -> { layout.setActiveMenuItem("manage-tickets"); loadManageTicketsPage(); });
        }

        if (hasRole("CLIENT")) {
            Button afishaBtn = layout.addMenuItem("afisha", "Афиша", "🎬");
            afishaBtn.setOnAction(e -> { layout.setActiveMenuItem("afisha"); loadAfishaPage(); });

            Button myTicketsBtn = layout.addMenuItem("my-tickets", "Мои билеты", "🎟");
            myTicketsBtn.setOnAction(e -> { layout.setActiveMenuItem("my-tickets"); loadMyTicketsPage(); });

            Button statsBtn = layout.addMenuItem("stats", "Статистика", "📊");
            statsBtn.setOnAction(e -> { layout.setActiveMenuItem("stats"); loadClientStats(); });
        }

        layout.addMenuSeparator();

        Button profileBtn = layout.addMenuItem("profile", "Профиль", "👤");
        profileBtn.setOnAction(e -> { layout.setActiveMenuItem("profile"); loadProfilePage(); });

        layout.addMenuSeparator();

        Button logoutBtn = layout.addMenuItem("logout", "Выход", "🚪");
        logoutBtn.setOnAction(e -> handleLogout());
    }

    @Override
    protected void loadDefaultContent() {
        layout.setActiveMenuItem("home");
        loadHomePage();
    }

    private void loadHomePage() {
        VBox content = createContentContainer();
        content.getChildren().add(createPageHeader(
            "Добро пожаловать, " + currentUser.getFullName() + "!",
            "Система управления кинотеатром"
        ));

        VBox quickActions = new VBox(12);
        quickActions.setPadding(new Insets(20));
        quickActions.setStyle(
            "-fx-background-color: #25262b; -fx-background-radius: 12;" +
            "-fx-border-color: #373a40; -fx-border-width: 1; -fx-border-radius: 12;"
        );

        Label actionsTitle = new Label("Быстрые действия");
        actionsTitle.getStyleClass().add("section-title");
        quickActions.getChildren().add(actionsTitle);

        if (hasRole("CASHIER")) {
            Button sellTicketBtn = new Button("🎟  Продать билет");
            ButtonStyles.applyPrimaryStyle(sellTicketBtn);
            sellTicketBtn.setOnAction(e -> { layout.setActiveMenuItem("tickets"); loadTicketsPage(); });
            quickActions.getChildren().add(sellTicketBtn);
        }

        if (hasRole("CLIENT")) {
            HBox clientActions = new HBox(12);
            Button browseBtn = new Button("🎬  Афиша");
            ButtonStyles.applyPrimaryStyle(browseBtn);
            browseBtn.setOnAction(e -> { layout.setActiveMenuItem("afisha"); loadAfishaPage(); });

            Button myTicketsBtn = new Button("🎟  Мои билеты");
            ButtonStyles.applyNeutralStyle(myTicketsBtn);
            myTicketsBtn.setOnAction(e -> { layout.setActiveMenuItem("my-tickets"); loadMyTicketsPage(); });

            clientActions.getChildren().addAll(browseBtn, myTicketsBtn);
            quickActions.getChildren().add(clientActions);
        }

        if (hasRole("ADMIN")) {
            Label adminLabel = new Label("У вас полный доступ ко всем разделам системы");
            adminLabel.setStyle("-fx-text-fill: #909399; -fx-font-size: 13px;");
            quickActions.getChildren().add(adminLabel);
        }

        content.getChildren().add(quickActions);
        setContent(content);
    }

    // === Pages ===

    private void loadAdminDashboard() {
        showLoading("Загрузка аналитики...");
        Platform.runLater(() -> {
            try { setContent(new AdminDashboardScreen(apiService).getRoot()); }
            catch (Exception e) { showError("Не удалось загрузить аналитику: " + e.getMessage()); }
        });
    }

    private void loadCashierDashboard() {
        showLoading("Загрузка статистики...");
        Platform.runLater(() -> {
            try { setContent(new CashierDashboardScreen(apiService).getRoot()); }
            catch (Exception e) { showError("Не удалось загрузить статистику: " + e.getMessage()); }
        });
    }

    private void loadAfishaPage() {
        showLoading("Загрузка афиши...");
        Platform.runLater(() -> {
            try { setContent(new ClientAfishaScreen(apiService, convertDtoToModelUser(currentUser)).getRoot()); }
            catch (Exception e) { showError("Не удалось загрузить афишу: " + e.getMessage()); }
        });
    }

    private void loadMyTicketsPage() {
        showLoading("Загрузка билетов...");
        Platform.runLater(() -> {
            try { setContent(new ClientTicketsScreen(apiService).getRoot()); }
            catch (Exception e) { showError("Не удалось загрузить билеты: " + e.getMessage()); }
        });
    }

    private void loadClientStats() {
        showLoading("Загрузка статистики...");
        Platform.runLater(() -> {
            try { setContent(new ClientStatsScreen(apiService).getRoot()); }
            catch (Exception e) { showError("Не удалось загрузить статистику: " + e.getMessage()); }
        });
    }

    private void loadMoviesPage() {
        showLoading("Загрузка...");
        Platform.runLater(() -> {
            try { setContent(new MoviesManagementScreen(navigationController, apiService).getRoot()); }
            catch (Exception e) { showError("Не удалось загрузить фильмы: " + e.getMessage()); }
        });
    }

    private void loadHallsPage() {
        showLoading("Загрузка...");
        Platform.runLater(() -> {
            try { setContent(new HallsManagementScreen(apiService).getRoot()); }
            catch (Exception e) { showError("Не удалось загрузить залы: " + e.getMessage()); }
        });
    }

    private void loadSessionsPage() {
        showLoading("Загрузка...");
        Platform.runLater(() -> {
            try { setContent(new SessionsManagementScreen(apiService).getRoot()); }
            catch (Exception e) { showError("Не удалось загрузить сеансы: " + e.getMessage()); }
        });
    }

    private void loadTicketsPage() {
        showLoading("Загрузка...");
        Platform.runLater(() -> {
            try { setContent(new TicketSalesScreen(apiService).getRoot()); }
            catch (Exception e) { showError("Не удалось загрузить: " + e.getMessage()); }
        });
    }

    private void loadManageTicketsPage() {
        showLoading("Загрузка...");
        Platform.runLater(() -> {
            try { setContent(new TicketsManagementScreen(apiService).getRoot()); }
            catch (Exception e) { showError("Не удалось загрузить билеты: " + e.getMessage()); }
        });
    }

    private void loadUsersPage() {
        showLoading("Загрузка...");
        Platform.runLater(() -> {
            try { setContent(new UsersManagementScreen(navigationController, apiService).getRoot()); }
            catch (Exception e) { showError("Не удалось загрузить пользователей: " + e.getMessage()); }
        });
    }

    private void loadProfilePage() {
        Platform.runLater(() -> {
            try {
                org.openjfx.model.User modelUser = convertDtoToModelUser(currentUser);
                setContent(new MyProfileScreen(navigationController, modelUser).getRoot());
            } catch (Exception e) { showError("Не удалось загрузить профиль: " + e.getMessage()); }
        });
    }

    private org.openjfx.model.User convertDtoToModelUser(UserDto dto) {
        org.openjfx.model.User user = new org.openjfx.model.User();
        user.setId(dto.getId());
        user.setUsername(dto.getUsername());
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole(org.openjfx.model.Role.valueOf(dto.getRole().toString()));
        return user;
    }

    private void handleLogout() {
        apiService.logout();
        navigationController.showLoginScreen();
    }
}
