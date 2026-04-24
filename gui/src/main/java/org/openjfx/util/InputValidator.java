package org.openjfx.util;

import java.util.ArrayList;
import java.util.List;

/**
 * InputValidator - валидация пользовательского ввода на стороне клиента
 * 
 * Проверяет корректность данных перед отправкой на сервер:
 * - Имя клиента (мин. 2 символа)
 * - Телефон (формат)
 * - Email (опциональный, формат)
 */
public class InputValidator {

    /** Результат валидации с списком ошибок */
    public static class ValidationResult {
        private final boolean valid;
        private final List<String> errors;

        public ValidationResult(boolean valid, List<String> errors) {
            this.valid = valid;
            this.errors = errors;
        }

        public boolean isValid() {
            return valid;
        }

        public List<String> getErrors() {
            return errors;
        }

        public String getErrorMessage() {
            return String.join("\n", errors);
        }

        public String getFirstError() {
            return errors.isEmpty() ? "" : errors.get(0);
        }
    }

    /**
     * Валидация имени клиента
     */
    public static ValidationResult validateClientName(String name) {
        List<String> errors = new ArrayList<>();

        if (name == null || name.trim().isEmpty()) {
            errors.add("Имя клиента обязательно");
        } else if (name.trim().length() < 3) {
            errors.add("Имя должно содержать минимум 2 символа");
        }

        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Валидация телефона
     */
    public static ValidationResult validatePhone(String phone) {
        List<String> errors = new ArrayList<>();

        if (phone == null || phone.trim().isEmpty()) {
            errors.add("Телефон обязателен");
        } else {
            String trimmedPhone = phone.trim();

            if (trimmedPhone.length() < 5) {
                errors.add("Телефон должен содержать минимум 5 символов");
            } else if (!trimmedPhone.matches("[0-9+\\-()\\s]+")) {
                errors.add("Телефон может содержать только цифры и символы +, -, (, )");
            }
        }

        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Валидация email (опциональное поле)
     */
    public static ValidationResult validateEmail(String email) {
        List<String> errors = new ArrayList<>();

        // Email необязателен, поэтому пустое значение валидно
        if (email != null && !email.trim().isEmpty()) {
            String trimmedEmail = email.trim();

            if (!trimmedEmail.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                errors.add("Некорректный формат email");
            }
        }

        return new ValidationResult(errors.isEmpty(), errors);
    }

    /**
     * Комплексная валидация данных клиента
     */
    public static ValidationResult validateClientData(String name, String phone, String email) {
        List<String> allErrors = new ArrayList<>();

        ValidationResult nameResult = validateClientName(name);
        if (!nameResult.isValid()) {
            allErrors.addAll(nameResult.getErrors());
        }

        ValidationResult phoneResult = validatePhone(phone);
        if (!phoneResult.isValid()) {
            allErrors.addAll(phoneResult.getErrors());
        }

        ValidationResult emailResult = validateEmail(email);
        if (!emailResult.isValid()) {
            allErrors.addAll(emailResult.getErrors());
        }

        return new ValidationResult(allErrors.isEmpty(), allErrors);
    }
}

