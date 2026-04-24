package org.openjfx.util;

import javafx.scene.control.Button;

/**
 * ButtonStyles - утилиты для применения CSS классов к кнопкам
 * 
 * Использует CSS классы из application.css:
 * - primary-button: для основных действий (Сохранить, Создать, Войти)
 * - danger-button: для опасных действий (Удалить)
 * - neutral-button: для обычных действий (Отмена, Назад)
 */
public class ButtonStyles {
    
    /**
     * Применить стиль основной кнопки действия (Сохранить, Создать, Войти)
     */
    public static void applyPrimaryStyle(Button button) {
        button.getStyleClass().add("primary-button");
    }
    
    /**
     * Применить стиль опасной кнопки (Удалить, Отменить запись)
     */
    public static void applyDangerStyle(Button button) {
        button.getStyleClass().add("danger-button");
    }
    
    /**
     * Применить стиль обычной кнопки (Отмена, Назад)
     */
    public static void applyNeutralStyle(Button button) {
        button.getStyleClass().add("neutral-button");
    }
}

