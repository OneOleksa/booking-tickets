package com.bookingTickets.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConfig {
    private static final String CONFIG_FILE = "application.properties";

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        Properties properties = loadProperties();
        loadDriver(value(properties, "DB_DRIVER", "db.driver"));

        return DriverManager.getConnection(
                value(properties, "DB_URL", "db.url"),
                value(properties, "DB_USER", "db.user"),
                value(properties, "DB_PASSWORD", "db.password")
        );
    }

    private static Properties loadProperties() throws SQLException {
        Properties properties = new Properties();

        try (InputStream inputStream = DatabaseConfig.class.getClassLoader()
                .getResourceAsStream(CONFIG_FILE)) {
            if (inputStream == null) {
                throw new SQLException("Файл " + CONFIG_FILE + " не знайдено у src/main/resources");
            }

            properties.load(inputStream);
            return properties;
        } catch (IOException e) {
            throw new SQLException("Не вдалося прочитати " + CONFIG_FILE, e);
        }
    }

    private static void loadDriver(String driverClassName) throws SQLException {
        try {
            Class.forName(driverClassName);
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC Driver не знайдено", e);
        }
    }

    private static String value(Properties properties, String envName, String propertyName) throws SQLException {
        String propertyValue = System.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }

        String envValue = System.getenv(envName);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }

        String fileValue = properties.getProperty(propertyName);
        if (fileValue != null && !fileValue.isBlank()) {
            return fileValue;
        }

        throw new SQLException("Не вказано налаштування " + propertyName);
    }
}
