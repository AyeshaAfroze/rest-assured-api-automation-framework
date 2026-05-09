package com.restassured.api.base;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class TestConfig {
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream inputStream = TestConfig.class
                .getClassLoader()
                .getResourceAsStream("config/test.properties")) {
            if (inputStream != null) {
                PROPERTIES.load(inputStream);
            }
        } catch (IOException exception) {
            throw new RuntimeException("Unable to load config/test.properties", exception);
        }
    }

    private TestConfig() {}

    public static String baseUrl() {
        return getRequiredProperty("baseUrl", "https://restful-booker.herokuapp.com");
    }

    public static String adminUsername() {
        return getRequiredProperty("adminUsername", "admin");
    }

    public static String adminPassword() {
        return getRequiredProperty("adminPassword", "password123");
    }

    public static int requestTimeoutMs() {
        return Integer.parseInt(getRequiredProperty("requestTimeoutMs", "15000"));
    }

    private static String getRequiredProperty(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = PROPERTIES.getProperty(key, defaultValue);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required config property: " + key);
        }
        return value.trim();
    }
}
