package service;

import dao.AuthDAO;
import dao.TransactionDAO;
import model.Admin;
import model.User;
import util.Config;
import util.PasswordHasher;
import util.PinHasher;
import util.Validator;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

/**
 * Service layer for authentication operations.
 * Contains business logic for user and admin authentication, registration, PIN management, password reset.
 */
public class AuthService {
    private static final AuthDAO authDAO = new AuthDAO();
    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * Authenticates an admin user.
     *
     * @param username Admin username
     * @param password Plaintext password
     * @return User object (admin) if successful, null otherwise
     */
    public User loginAdmin(String username, String password) {
        if (Validator.isBlank(username) || Validator.isBlank(password)) {
            return null;
        }
        return authDAO.adminLogin(username, password);
    }

    /**
     * Authenticates a regular user.
     *
     * @param accountNumber Account number
     * @param password Plaintext password
     * @return User object if successful, null otherwise
     */
    public User loginUser(String accountNumber, String password) {
        if (!Validator.isValidAccountNumber(accountNumber) || Validator.isBlank(password)) {
            return null;
        }
        User user = authDAO.userLogin(accountNumber, password);
        // If user logged in and password needs rehashing, update
        if (user != null) {
            // Check if password hash needs upgrading (handled in DAO during login)
        }
        return user;
    }

    /**
     * Registers a new user account with mandatory PIN and optional custom account number.
     *
     * @param userName User's full name
     * @param phoneNumber Phone number
     * @param password Plaintext password
     * @param pin Plaintext PIN (4-8 digits)
     * @param email Email address (optional, may be null)
     * @param customAccountNumber Optional custom account number (if null, auto-generates)
     * @param initialDeposit Optional initial deposit amount (if null or zero, balance starts at 0)
     * @return The created User object with account number set, or null if failed
     */
    public User registerUser(String userName, String phoneNumber, String password, String pin, String email, String customAccountNumber, java.math.BigDecimal initialDeposit) {
        System.out.println("[DEBUG AuthService] registerUser called with: userName=" + userName + ", phoneNumber=" + phoneNumber + ", email=" + email + ", customAccountNumber=" + customAccountNumber + ", initialDeposit=" + initialDeposit);

        // Validate inputs
        if (!Validator.isValidUserName(userName)) {
            System.out.println("[DEBUG AuthService] Invalid username format");
            return null;
        }
        if (!Validator.isValidPhoneNumber(phoneNumber)) {
            System.out.println("[DEBUG AuthService] Invalid phone number format. Length: " + phoneNumber.length());
            return null;
        }
        if (pin == null || pin.length() < 4 || pin.length() > 8 || !pin.matches("\\d+")) {
            System.out.println("[DEBUG AuthService] Invalid PIN format (must be 4-8 digits)");
            return null;
        }
        if (!Validator.isNotBlank(password) || password.length() < 6) {
            System.out.println("[DEBUG AuthService] Password invalid or too short");
            return null;
        }
        // Email optional, but if provided must be valid format
        if (email != null && !email.isEmpty() && !Validator.isValidEmail(email)) {
            System.out.println("[DEBUG AuthService] Invalid email format");
            return null;
        }

        // Determine account number: use custom if provided and valid, else auto-generate
        String accountNumber;
        if (customAccountNumber != null && !customAccountNumber.trim().isEmpty()) {
            if (!Validator.isValidAccountNumber(customAccountNumber)) {
                System.out.println("[DEBUG AuthService] Invalid custom account number format");
                return null;
            }
            if (authDAO.accountNumberExists(customAccountNumber)) {
                System.out.println("[DEBUG AuthService] Custom account number already exists");
                return null;
            }
            accountNumber = customAccountNumber;
            System.out.println("[DEBUG AuthService] Using custom account number: " + accountNumber);
        } else {
            // Generate unique account number
            int attempts = 0;
            do {
                accountNumber = generateAccountNumber();
                attempts++;
                if (attempts > 10) {
                    System.out.println("[DEBUG AuthService] Failed to generate unique account number after 10 attempts");
                    return null;
                }
            } while (authDAO.accountNumberExists(accountNumber));
            System.out.println("[DEBUG AuthService] Generated account number: " + accountNumber);
        }

        // Hash the password
        String passwordHash = PasswordHasher.hashPassword(password);
        System.out.println("[DEBUG AuthService] Password hashed successfully");

        // Hash the PIN
        String pinHash = PinHasher.hashPin(pin);
        System.out.println("[DEBUG AuthService] PIN hashed successfully");

        // Create user object
        User user = new User();
        user.setAccountNumber(accountNumber);
        user.setUserName(userName);
        user.setPhoneNumber(phoneNumber);
        user.setPasswordHash(passwordHash);
        user.setPinHash(pinHash);
        user.setEmail(email != null ? email : null);
        // Set initial balance (if provided, otherwise ZERO)
        if (initialDeposit != null && initialDeposit.compareTo(java.math.BigDecimal.ZERO) > 0) {
            user.setBalance(initialDeposit);
        } else {
            user.setBalance(java.math.BigDecimal.ZERO);
        }
        user.setRole("USER");
        user.setCreatedAt(java.time.LocalDateTime.now());
        // Apply default limits from config
        user.setDailyWithdrawalLimit(java.math.BigDecimal.valueOf(Config.getDefaultDailyWithdrawalLimit()));
        user.setTransactionLimit(java.math.BigDecimal.valueOf(Config.getDefaultTransactionLimit()));
        user.setInterestRate(java.math.BigDecimal.valueOf(Config.getDefaultInterestRate()));
        user.setActive(true);

        // Save to database
        boolean success = authDAO.createUser(user);
        System.out.println("[DEBUG AuthService] DAO createUser returned: " + success);
        if (success) {
            System.out.println("[DEBUG AuthService] User created successfully with account: " + accountNumber);
            return user;
        }
        System.out.println("[DEBUG AuthService] Failed to save user to database");
        return null;
    }

    /**
     * Backward compatibility: register without email and custom account number
     */
    public User registerUser(String userName, String phoneNumber, String password, String pin) {
        return registerUser(userName, phoneNumber, password, pin, null, null, java.math.BigDecimal.ZERO);
    }

    /**
     * Backward compatibility: register without custom account number and initial deposit
     */
    public User registerUser(String userName, String phoneNumber, String password, String pin, String email) {
        return registerUser(userName, phoneNumber, password, pin, email, null, java.math.BigDecimal.ZERO);
    }

    // Generate random 10-digit account number (as String)
    private String generateAccountNumber() {
        long number = 1000000000L + (long)(Math.random() * 9000000000L);
        return Long.toString(number);
    }

    // ===== PIN Management =====

    /**
     * Verifies a user's PIN.
     *
     * @param accountNumber Account number
     * @param pin Plaintext PIN
     * @return true if valid
     */
    public boolean verifyPin(String accountNumber, String pin) {
        if (Validator.isBlank(accountNumber) || Validator.isBlank(pin)) {
            return false;
        }
        dao.AccountDAO accountDAO = new dao.AccountDAO();
        String pinHash = accountDAO.getPinHash(accountNumber);
        if (pinHash == null) {
            return false; // PIN not set
        }
        return PinHasher.verifyPin(pin, pinHash);
    }

    /**
     * Sets or updates a user's PIN.
     *
     * @param accountNumber Account number
     * @param pin New PIN (plaintext)
     * @return true if successful
     */
    public boolean setPin(String accountNumber, String pin) {
        if (Validator.isBlank(accountNumber) || Validator.isBlank(pin) || pin.length() < 4 || pin.length() > 8 || !pin.matches("\\d+")) {
            return false;
        }
        String pinHash = PinHasher.hashPin(pin);
        dao.AccountDAO accountDAO = new dao.AccountDAO();
        return accountDAO.setPinHash(accountNumber, pinHash);
    }

    /**
     * Checks if a user has a PIN set.
     *
     * @param accountNumber Account number
     * @return true if PIN exists
     */
    public boolean hasPin(String accountNumber) {
        dao.AccountDAO accountDAO = new dao.AccountDAO();
        String pinHash = accountDAO.getPinHash(accountNumber);
        return pinHash != null && !pinHash.trim().isEmpty();
    }

    // ===== Password Reset =====

    /**
     * Generates a password reset token for an account (by account number or email).
     *
     * @param identifier Account number or email
     * @return Reset token (plain) if successful, null otherwise
     */
    public String generatePasswordResetToken(String identifier) {
        dao.AccountDAO accountDAO = new dao.AccountDAO();
        model.User user = null;
        // Try to find by account number first if numeric and length matches account number pattern
        if (Validator.isValidAccountNumber(identifier)) {
            user = accountDAO.findByAccountNumber(identifier);
        }
        if (user == null) {
            // Try by email
            user = accountDAO.findByEmail(identifier);
        }
        if (user == null) {
            return null;
        }

        // Generate secure token
        byte[] tokenBytes = new byte[32];
        RANDOM.nextBytes(tokenBytes);
        String token = Base64.getEncoder().encodeToString(tokenBytes);
        LocalDateTime expires = LocalDateTime.now().plusHours(1);
        boolean updated = accountDAO.updatePasswordResetToken(user.getAccountNumber(), token, expires);
        if (updated) {
            return token; // Should send email containing this token (email feature deferred)
        }
        return null;
    }

    /**
     * Resets a user's password using a valid reset token.
     *
     * @param token Reset token
     * @param newPassword New password (plaintext)
     * @return true if successful
     */
    public boolean resetPassword(String token, String newPassword) {
        if (Validator.isBlank(token) || Validator.isBlank(newPassword) || newPassword.length() < 6) {
            return false;
        }
        dao.AccountDAO accountDAO = new dao.AccountDAO();
        // Lookup user by token (also checks expiry)
        model.User user = accountDAO.findByPasswordResetToken(token);
        if (user == null) {
            return false;
        }
        // Hash new password
        String newHash = PasswordHasher.hashPassword(newPassword);
        // Update password
        boolean updated = authDAO.updateUserPassword(user.getAccountNumber(), newHash);
        if (updated) {
            // Clear reset token
            accountDAO.clearPasswordResetToken(user.getAccountNumber());
        }
        return updated;
    }

    /**
     * Clears password reset token (after use or expiry).
     */
    public boolean clearPasswordResetToken(String accountNumber) {
        dao.AccountDAO accountDAO = new dao.AccountDAO();
        return accountDAO.clearPasswordResetToken(accountNumber);
    }

    // ===== Others =====

    public boolean accountNumberExists(String accountNumber) {
        return authDAO.accountNumberExists(accountNumber);
    }

    /**
     * Change user password (when logged in).
     */
    public boolean changePassword(String accountNumber, String oldPassword, String newPassword) {
        // Verify old password
        User user = authDAO.userLogin(accountNumber, oldPassword);
        if (user == null) {
            return false;
        }
        // Hash new password
        String newHash = PasswordHasher.hashPassword(newPassword);
        // Update via AuthDAO
        return authDAO.updateUserPassword(accountNumber, newHash);
    }

    /**
     * Creates an admin account (if not exists).
     *
     * @param username Admin username
     * @param password Plaintext password
     * @return true if created, false if already exists or error
     */
    public boolean createAdmin(String username, String password) {
        if (Validator.isBlank(username) || Validator.isBlank(password)) {
            return false;
        }
        String hash = PasswordHasher.hashPassword(password);
        return authDAO.createAdmin(username, hash);
    }

    /**
     * Checks if an admin exists by username.
     */
    public boolean adminExists(String username) {
        return authDAO.getAdminByUsername(username) != null;
    }

    // ===== Admin Recovery =====

    /**
     * Generates password reset token for an admin account.
     *
     * @param username Admin username
     * @return Reset token if successful, null otherwise
     */
    public String generateAdminResetToken(String username) {
        if (Validator.isBlank(username)) {
            return null;
        }
        // Verify admin exists
        Admin admin = authDAO.getAdminByUsername(username);
        if (admin == null) {
            System.out.println("[DEBUG AuthService] Admin not found for username: " + username);
            return null;
        }

        // Generate OTP (6-digit numeric code)
        String token = String.format("%06d", 100000 + RANDOM.nextInt(900000));
        LocalDateTime expires = LocalDateTime.now().plusMinutes(10); // 10 minutes expiry

        boolean updated = authDAO.updateAdminResetToken(username, token, expires);
        if (updated) {
            System.out.println("[DEBUG AuthService] Admin reset token generated for: " + username);
            return token; // In production, email this token
        }
        return null;
    }

    /**
     * Resets admin password using a valid token.
     *
     * @param token Reset token
     * @param newPassword New password (plaintext)
     * @return true if successful
     */
    public boolean resetAdminPassword(String token, String newPassword) {
        if (Validator.isBlank(token) || Validator.isBlank(newPassword) || newPassword.length() < 6) {
            return false;
        }
        Admin admin = authDAO.getAdminByResetToken(token);
        if (admin == null) {
            System.out.println("[DEBUG AuthService] Invalid or expired admin reset token");
            return false;
        }

        String newHash = PasswordHasher.hashPassword(newPassword);
        boolean updated = authDAO.updateAdminPassword(admin.getUsername(), newHash);
        if (updated) {
            // Clear reset token
            authDAO.clearAdminResetToken(admin.getUsername());
            System.out.println("[DEBUG AuthService] Admin password reset successful for: " + admin.getUsername());
        }
        return updated;
    }

    /**
     * Finds admin username by email (forgot username).
     *
     * @param email Admin email
     * @return Username if found, null otherwise
     */
    public String findAdminUsernameByEmail(String email) {
        if (Validator.isBlank(email) || !Validator.isValidEmail(email)) {
            return null;
        }
        return authDAO.findAdminUsernameByEmail(email);
    }

    /**
     * Finds user account number by email (forgot account number).
     *
     * @param email User email
     * @return Account number if found, null otherwise
     */
    public String findAccountNumberByEmail(String email) {
        if (Validator.isBlank(email) || !Validator.isValidEmail(email)) {
            return null;
        }
        dao.AccountDAO accountDAO = new dao.AccountDAO();
        User user = accountDAO.findByEmail(email);
        return user != null ? user.getAccountNumber() : null;
    }
}
