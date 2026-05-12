package util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Configuration loader for the Banking System.
 * Loads properties from config/config.properties file.
 * Provides typed access to configuration values.
 */
public class Config {
    private static final Properties properties = new Properties();
    private static boolean loaded = false;

    static {
        load();
    }

    private Config() {
        // Prevent instantiation
    }

    private static void load() {
        try (InputStream input = Config.class.getClassLoader()
                .getResourceAsStream("config/config.properties")) {

            if (input == null) {
                System.err.println("Warning: config/config.properties not found in classpath. Using defaults.");
                // Set defaults
                properties.setProperty("db.url", "jdbc:mysql://localhost:3306/banking?useSSL=false&serverTimezone=UTC");
                properties.setProperty("db.username", "root");
                properties.setProperty("db.password", "1234");
                properties.setProperty("db.driver", "com.mysql.cj.jdbc.Driver");
                properties.setProperty("db.pool.maximumPoolSize", "10");
                properties.setProperty("app.session.timeout", "30");
                properties.setProperty("security.bcrypt.strength", "12");
                // Defaults for new features:
                properties.setProperty("limits.daily_withdrawal.default", "10000.00");
                properties.setProperty("limits.transaction.default", "5000.00");
                properties.setProperty("interest.rate.default", "0.00");
                properties.setProperty("interest.cron", "0 0 0 1 * *"); // Monthly on 1st
                properties.setProperty("security.pin.max_attempts", "3");
                properties.setProperty("security.pin.lockout_minutes", "15");
            } else {
                properties.load(input);
                System.out.println("Configuration loaded successfully from config/config.properties");
            }
            loaded = true;
        } catch (IOException e) {
            System.err.println("Error loading configuration: " + e.getMessage());
            throw new ExceptionInInitializerError("Failed to load configuration");
        }
    }

    public static String get(String key) {
        return properties.getProperty(key);
    }

    public static String get(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public static int getInt(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) return defaultValue;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) return defaultValue;
        return Boolean.parseBoolean(value);
    }

    public static double getDouble(String key, double defaultValue) {
        String value = properties.getProperty(key);
        if (value == null) return defaultValue;
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    // Database-specific accessors
    public static String getDbUrl() {
        return get("db.url");
    }

    public static String getDbUsername() {
        return get("db.username");
    }

    public static String getDbPassword() {
        return get("db.password");
    }

    public static String getDbDriver() {
        return get("db.driver");
    }

    public static int getMaxPoolSize() {
        return getInt("db.pool.maximumPoolSize", 10);
    }

    public static int getMinIdle() {
        return getInt("db.pool.minimumIdle", 5);
    }

    public static int getConnectionTimeout() {
        return getInt("db.pool.connectionTimeout", 30000);
    }

    public static int getIdleTimeout() {
        return getInt("db.pool.idleTimeout", 600000);
    }

    public static int getMaxLifetime() {
        return getInt("db.pool.maxLifetime", 1800000);
    }

    // Application settings
    public static int getSessionTimeout() {
        return getInt("app.session.timeout", 30);
    }

    public static boolean isSessionCookieHttpOnly() {
        return getBoolean("app.session.cookie.httpOnly", true);
    }

    public static boolean isSessionCookieSecure() {
        return getBoolean("app.session.cookie.secure", false);
    }

    public static int getCsrfTokenExpiryMinutes() {
        return getInt("app.csrf.token.expiry.minutes", 30);
    }

    public static int getBcryptStrength() {
        return getInt("security.bcrypt.strength", 12);
    }

    // New feature: Limits defaults
    public static double getDefaultDailyWithdrawalLimit() {
        return getDouble("limits.daily_withdrawal.default", 10000.00);
    }

    public static double getDefaultTransactionLimit() {
        return getDouble("limits.transaction.default", 5000.00);
    }

    public static double getDefaultInterestRate() {
        return getDouble("interest.rate.default", 0.00);
    }

    // Interest calculation cron expression
    public static String getInterestCron() {
        return get("interest.cron", "0 0 0 1 * *");
    }

    // PIN security
    public static int getPinMaxAttempts() {
        return getInt("security.pin.max_attempts", 3);
    }

    public static int getPinLockoutMinutes() {
        return getInt("security.pin.lockout_minutes", 15);
    }
}
