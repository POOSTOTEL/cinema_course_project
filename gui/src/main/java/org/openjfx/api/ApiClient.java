package org.openjfx.api;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.openjfx.api.exception.ApiException;
import org.openjfx.config.ConfigLoader;
import org.openjfx.dto.common.ErrorResponse;

import java.io.IOException;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * ApiClient - низкоуровневый HTTP клиент для REST API
 * 
 * Функции:
 * - GET/POST/PUT/DELETE запросы к серверу
 * - Session-based Authentication (с cookies)
 * - Автоматическое управление JSESSIONID cookie
 * - Сериализация/десериализация JSON (Jackson)
 * - Обработка ошибок HTTP
 */
public class ApiClient {
    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final CookieManager cookieManager;

    public ApiClient() {
        ConfigLoader config = ConfigLoader.getInstance();
        this.baseUrl = config.getServerBaseUrl();

        // CookieManager автоматически сохраняет и отправляет cookies (включая
        // JSESSIONID)
        this.cookieManager = new CookieManager();
        this.cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ALL);

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(config.getConnectionTimeout()))
                .cookieHandler(cookieManager) // Включаем автоматическое управление cookies
                .build();

        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    /**
     * Очищает все cookies (включая JSESSIONID)
     * Используется при logout
     */
    public void clearCookies() {
        cookieManager.getCookieStore().removeAll();
    }

    /**
     * GET запрос
     */
    public ApiResponse get(String endpoint) throws IOException, InterruptedException {
        ConfigLoader config = ConfigLoader.getInstance();
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .timeout(Duration.ofSeconds(config.getRequestTimeout()))
                .GET();

        HttpRequest request = builder.build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        return new ApiResponse(response.statusCode(), response.body());
    }

    /**
     * POST запрос
     */
    public ApiResponse post(String endpoint, Object body) throws IOException, InterruptedException {
        String jsonBody = objectMapper.writeValueAsString(body);
        ConfigLoader config = ConfigLoader.getInstance();

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .timeout(Duration.ofSeconds(config.getRequestTimeout()))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody));

        HttpRequest request = builder.build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        return new ApiResponse(response.statusCode(), response.body());
    }

    /**
     * PUT запрос
     */
    public ApiResponse put(String endpoint, Object body) throws IOException, InterruptedException {
        String jsonBody = objectMapper.writeValueAsString(body);
        ConfigLoader config = ConfigLoader.getInstance();

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .timeout(Duration.ofSeconds(config.getRequestTimeout()))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(jsonBody));

        HttpRequest request = builder.build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        return new ApiResponse(response.statusCode(), response.body());
    }

    /**
     * DELETE запрос
     */
    public ApiResponse delete(String endpoint) throws IOException, InterruptedException {
        ConfigLoader config = ConfigLoader.getInstance();
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + endpoint))
                .timeout(Duration.ofSeconds(config.getRequestTimeout()))
                .DELETE();

        HttpRequest request = builder.build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        return new ApiResponse(response.statusCode(), response.body());
    }

    /**
     * Парсит JSON ответ в объект
     */
    public <T> T parseResponse(String json, Class<T> clazz) throws IOException {
        return objectMapper.readValue(json, clazz);
    }

    /**
     * Парсит JSON ответ в объект с использованием TypeReference (для generic типов)
     */
    public <T> T parseResponse(String json, TypeReference<T> typeReference) throws IOException {
        return objectMapper.readValue(json, typeReference);
    }

    /**
     * Извлекает детальную информацию об ошибке из ответа сервера
     */
    public ApiException createApiException(ApiResponse response, String endpoint, String defaultMessage) {
        try {
            // Пытаемся распарсить как ErrorResponse (это основной формат ошибок)
            ErrorResponse errorResponse = parseResponse(response.getBody(), ErrorResponse.class);

            return new ApiException(
                    defaultMessage,
                    response.getStatusCode(),
                    errorResponse.getBestErrorMessage(),
                    endpoint);
        } catch (Exception ex) {
            // Если не получилось распарсить как ErrorResponse, пытаемся как ApiResponse
            try {
                org.openjfx.dto.common.ApiResponse<Object> apiResponse = parseResponse(
                        response.getBody(),
                        new TypeReference<org.openjfx.dto.common.ApiResponse<Object>>() {
                        });

                if (apiResponse.getError() != null && !apiResponse.getError().isEmpty()) {
                    return new ApiException(
                            defaultMessage,
                            response.getStatusCode(),
                            apiResponse.getError(),
                            endpoint);
                }
            } catch (Exception e) {
                // Если и это не сработало, просто используем тело ответа
            }
        }

        // Если ничего не сработало, возвращаем базовое исключение
        String serverMessage = response.getBody();
        if (serverMessage != null && serverMessage.length() > 200) {
            serverMessage = serverMessage.substring(0, 200) + "...";
        }

        return new ApiException(
                defaultMessage,
                response.getStatusCode(),
                serverMessage,
                endpoint);
    }

    /**
     * Проверяет успешность ответа и бросает ApiException в случае ошибки
     */
    public void checkResponse(ApiResponse response, String endpoint, String defaultMessage) throws ApiException {
        if (!response.isSuccess()) {
            throw createApiException(response, endpoint, defaultMessage);
        }
    }

    /**
     * Простой класс ответа API
     */
    public static class ApiResponse {
        private final int statusCode;
        private final String body;

        public ApiResponse(int statusCode, String body) {
            this.statusCode = statusCode;
            this.body = body;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public String getBody() {
            return body;
        }

        public boolean isSuccess() {
            return statusCode >= 200 && statusCode < 300;
        }

        public boolean isUnauthorized() {
            return statusCode == 401;
        }

        public boolean isForbidden() {
            return statusCode == 403;
        }
    }
}
