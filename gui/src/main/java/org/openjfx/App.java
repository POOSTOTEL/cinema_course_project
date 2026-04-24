package org.openjfx;

import javafx.application.Application;
import javafx.stage.Stage;
import org.openjfx.controller.MainNavigationController;

/**
 * App - точка входа в JavaFX приложение
 * 
 * Клиент для системы управления кинотеатром
 * Инициализирует главное окно и передает управление MainNavigationController
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Кинотеатр - Система управления");
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        // Создаем главный навигационный контроллер и начинаем с авторизации
        MainNavigationController navigationController = new MainNavigationController(primaryStage);
        navigationController.showLogin();

        primaryStage.show();
    }

    public static void main(String[] args) {
        // Устанавливаем системные свойства для лучшего отображения
        System.setProperty("javafx.preloader", "");

        launch(args);
    }
}
