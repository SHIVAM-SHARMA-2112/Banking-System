package listener;

import service.AuthService;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Application initializer.
 * Runs on application startup to perform any necessary initialization.
 * Currently creates a default admin account if none exists.
 */
@WebListener
public class AppInitializer implements javax.servlet.ServletContextListener {

    private final AuthService authService = new AuthService();

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("Banking System starting up...");

        // Attempt to create default admin account if none exists
        try {
            // The createAdmin method will fail if username already exists, which we ignore.
            boolean created = authService.createAdmin("admin", "admin123");
            if (created) {
                System.out.println("Default admin account created.");
                System.out.println("Username: admin");
                System.out.println("Password: admin123");
                System.out.println("Please change the password after first login.");
            } else {
                System.out.println("Admin account already exists or could not be created.");
            }
        } catch (Exception e) {
            System.err.println("Error during initial admin creation: " + e.getMessage());
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Cleanup if needed
    }
}
