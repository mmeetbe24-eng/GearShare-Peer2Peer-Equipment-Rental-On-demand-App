package com.gearshare.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Unit 3: Application Configuration Manager using java.util.Properties.
 * Reads config.properties from classpath or file system.
 */
public class AppConfig {
    private static final Properties properties = new Properties();
    private static boolean initialized = false;

    public static synchronized void loadConfig() {
        if (initialized) return;

        // Try classpath first
        try (InputStream input = AppConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (input != null) {
                properties.load(input);
                initialized = true;
                return;
            }
        } catch (IOException ignored) {}

        // Fallback to local file
        try (InputStream input = new FileInputStream("src/main/resources/config.properties")) {
            properties.load(input);
            initialized = true;
        } catch (IOException e) {
            System.err.println("[AppConfig] Warning: config.properties not found, using built-in defaults: " + e.getMessage());
            setDefaults();
            initialized = true;
        }
    }

    private static void setDefaults() {
        properties.setProperty("app.name", "GearShare P2P Equipment Rental");
        properties.setProperty("db.url", "jdbc:sqlite:gearshare.db");
        properties.setProperty("server.port", "8080");
        properties.setProperty("pricing.weekend.surge.multiplier", "1.20");
        properties.setProperty("pricing.longterm.discount.percentage", "0.10");
        properties.setProperty("deposit.rate.electronics", "0.25");
        properties.setProperty("deposit.rate.machinery", "0.15");
        properties.setProperty("deposit.rate.vehicle", "0.10");
    }

    public static String getProperty(String key, String defaultValue) {
        if (!initialized) loadConfig();
        return properties.getProperty(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        try {
            return Integer.parseInt(getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static double getDouble(String key, double defaultValue) {
        try {
            return Double.parseDouble(getProperty(key, String.valueOf(defaultValue)));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
