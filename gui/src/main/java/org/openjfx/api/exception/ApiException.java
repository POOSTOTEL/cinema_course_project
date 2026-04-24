package org.openjfx.api.exception;

/**
 * ApiException - исключение для ошибок при вызове REST API
 * 
 * Содержит детали ошибки:
 * - statusCode: HTTP код (401, 403, 404, 500 и т.д.)
 * - serverMessage: сообщение от сервера
 * - endpoint: URL эндпоинта
 * 
 * Предоставляет методы для определения типа ошибки (auth, validation, server)
 */
public class ApiException extends Exception {
    private final int statusCode;
    private final String serverMessage;
    private final String endpoint;

    public ApiException(String message) {
        super(message);
        this.statusCode = 0;
        this.serverMessage = null;
        this.endpoint = null;
    }

    public ApiException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
        this.serverMessage = null;
        this.endpoint = null;
    }

    public ApiException(String message, int statusCode, String serverMessage) {
        super(message);
        this.statusCode = statusCode;
        this.serverMessage = serverMessage;
        this.endpoint = null;
    }

    public ApiException(String message, int statusCode, String serverMessage, String endpoint) {
        super(message);
        this.statusCode = statusCode;
        this.serverMessage = serverMessage;
        this.endpoint = endpoint;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getServerMessage() {
        return serverMessage;
    }

    public String getEndpoint() {
        return endpoint;
    }

    /**
     * Возвращает наиболее подходящее сообщение об ошибке
     */
    public String getBestErrorMessage() {
        if (serverMessage != null && !serverMessage.isEmpty()) {
            return serverMessage;
        }
        return getMessage();
    }

    /**
     * Проверяет, является ли ошибка ошибкой аутентификации
     */
    public boolean isAuthenticationError() {
        return statusCode == 401;
    }

    /**
     * Проверяет, является ли ошибка ошибкой авторизации
     */
    public boolean isAuthorizationError() {
        return statusCode == 403;
    }

    /**
     * Проверяет, является ли ошибка ошибкой валидации
     */
    public boolean isValidationError() {
        return statusCode == 400;
    }

    /**
     * Проверяет, является ли ошибка серверной ошибкой
     */
    public boolean isServerError() {
        return statusCode >= 500;
    }
}
