package org.openjfx.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigLoader - загрузка конфигурации из application.properties (Singleton)
 * 
 * Читает настройки клиента:
 * - server.base.url: адрес сервера (по умолчанию http://localhost:8080)
 * - server.connection.timeout: таймаут соединения
 * - app.name, app.version: информация о приложении
 */
public class ConfigLoader {
    private static final String CONFIG_FILE = "/application.properties";
    private static ConfigLoader instance;
    private Properties properties;

    private ConfigLoader() {
        loadProperties();
    }

    public static ConfigLoader getInstance() {
        if (instance == null) {
            instance = new ConfigLoader();
        }
        return instance;
    }

    private void loadProperties() {
        properties = new Properties();
        try (InputStream inputStream = getClass().getResourceAsStream(CONFIG_FILE)) {
            if (inputStream != null) {
                properties.load(inputStream);
            } else {
                System.err.println("Конфигурационный файл не найден: " + CONFIG_FILE);
                // Устанавливаем значения по умолчанию
                setDefaultProperties();
            }
        } catch (IOException e) {
            System.err.println("Ошибка загрузки конфигурации: " + e.getMessage());
            setDefaultProperties();
        }
    }

    private void setDefaultProperties() {
        properties.setProperty("server.base.url", "http://localhost:8080");
        properties.setProperty("server.connection.timeout", "10");
        properties.setProperty("server.request.timeout", "30");
        properties.setProperty("app.name", "Cinema Client");
        properties.setProperty("app.version", "1.0.0");
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public int getIntProperty(String key, int defaultValue) {
        try {
            String value = properties.getProperty(key);
            return value != null ? Integer.parseInt(value) : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // Удобные методы для часто используемых настроек
    public String getServerBaseUrl() {
        return getProperty("server.base.url", "http://localhost:8080");
    }

    public int getConnectionTimeout() {
        return getIntProperty("server.connection.timeout", 10);
    }

    public int getRequestTimeout() {
        return getIntProperty("server.request.timeout", 30);
    }

    public String getAppName() {
        return getProperty("app.name", "Cinema Client");
    }

    public String getAppVersion() {
        return getProperty("app.version", "1.0.0");
    }
}
