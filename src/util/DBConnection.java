package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connection utility.
 * Creates new connections on demand using configuration.
 * For production, consider using a connection pool like HikariCP.
 */
public class DBConnection {

    static {
        try {
            String driver = Config.getDbDriver();
            Class.forName(driver);
            System.out.println("Database driver loaded: " + driver);
        } catch (ClassNotFoundException e) {
            System.err.println("Failed to load database driver: " + e.getMessage());
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBConnection() {
        // Prevent instantiation
    }

    /**
     * Creates and returns a new database connection.
     * Caller is responsible for closing the connection.
     */
    public static Connection getConnection() throws SQLException {
        String url = Config.getDbUrl();
        String user = Config.getDbUsername();
        String password = Config.getDbPassword();
        return DriverManager.getConnection(url, user, password);
    }
}
