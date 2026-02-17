package edu.univ.erp.util;

import java.io.InputStream;
import java.util.Properties;

public final class DbConfig {

    private static final Properties PROPERTIES = new Properties();

    static {
        final String resourceName = "db.properties";

        try (InputStream in = DbConfig.class
                .getClassLoader()
                .getResourceAsStream(resourceName)) {

            if (in == null) {
                throw new RuntimeException(
                        "'" + resourceName + "' not found on classpath. " +
                                "Ensure it exists under 'src/main/resources/" + resourceName + "'.");
            }

            PROPERTIES.load(in);

        } catch (Exception e) {
            throw new RuntimeException("Failed to load '" + resourceName + "'.", e);
        }
    }

    private DbConfig() {
    }

    public static String get(String key) {
        String value = PROPERTIES.getProperty(key);

        if (value == null || value.trim().isEmpty()) {
            String envKey = key.replace(".", "_").toUpperCase();
            value = System.getenv(envKey);
        }

        if (value == null || value.trim().isEmpty()) {
            throw new RuntimeException(
                    "Missing required DB config key: '" + key + "'\n" +
                            "  → Not found in db.properties\n" +
                            "  → Not found in environment variable: " + key.replace(".", "_").toUpperCase() + "\n" +
                            "  → Please check your configuration or see README.md for setup instructions.");
        }
        return value.trim();
    }

    public static String getOrDefault(String key, String defaultValue) {
        try {
            return get(key);
        } catch (RuntimeException e) {
            return defaultValue;
        }
    }

    public static int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new RuntimeException(
                    "Invalid integer value for key '" + key + "': " + value, e);
        }
    }

}
