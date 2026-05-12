package dao;

import model.Admin;
import model.User;
import util.DBConnection;
import util.PasswordHasher;
import java.sql.*;
import java.time.LocalDateTime;

/**
 * Data Access Object for authentication operations.
 * Handles admin and user login, registration.
 */
public class AuthDAO {
    /**
     * Validates admin credentials.
     *
     * @param username Admin username
     * @param password Plaintext password (will be hashed for comparison)
     * @return User object if valid, null otherwise
     */
    public User adminLogin(String username, String password) {
        String sql = "SELECT * FROM admin_info WHERE Admin_Name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("Admin_Password");
                    // Check if it's an old plaintext password (migration path)
                    boolean valid;
                    if (storedHash.startsWith("PBKDF2$")) {
                        valid = PasswordHasher.verifyPassword(password, storedHash);
                    } else {
                        // Plain text comparison - weak but for migration
                        valid = storedHash.equals(password);
                        // If plain text matches, rehash to modern format
                        if (valid) {
                            String newHash = PasswordHasher.hashPassword(password);
                            updateAdminPassword(username, newHash);
                        }
                    }
                    if (valid) {
                        User admin = new User();
                        admin.setId(rs.getInt("Admin_ID"));
                        admin.setUserName(rs.getString("Admin_Name"));
                        admin.setRole("ADMIN");
                        return admin;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Admin login error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Validates user credentials.
     *
     * @param accountNumber Account number
     * @param password Plaintext password
     * @return User object if valid, null otherwise
     */
    public User userLogin(String accountNumber, String password) {
        String sql = "SELECT * FROM users WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    boolean valid;
                    if (storedHash == null || storedHash.isEmpty() || !storedHash.startsWith("PBKDF2$")) {
                        // Plain text or empty - check plain
                        String plainPwd = rs.getString("password") != null ? rs.getString("password") : "";
                        valid = plainPwd.equals(password);
                        if (valid) {
                            // Rehash
                            String newHash = PasswordHasher.hashPassword(password);
                            updateUserPassword(accountNumber, newHash);
                        }
                    } else {
                        valid = PasswordHasher.verifyPassword(password, storedHash);
                    }
                    if (valid) {
                        User user = mapResultSetToUser(rs);
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("User login error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Creates a new user account.
     *
     * @param user User object with fields set (passwordHash must be pre-hashed)
     * @return true if successful, false otherwise
     */
    public boolean createUser(User user) {
        // Include all v2.0 fields
        String sql = "INSERT INTO users (account_number, user_name, phone_number, password_hash, pin_hash, balance, role, created_at, email, daily_withdrawal_limit, transaction_limit, interest_rate, is_active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getAccountNumber());
            ps.setString(2, user.getUserName());
            ps.setString(3, user.getPhoneNumber());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, user.getPinHash()); // may be null initially if not set
            ps.setBigDecimal(6, user.getBalance());
            ps.setString(7, user.getRole() != null ? user.getRole() : "USER");
            ps.setTimestamp(8, Timestamp.valueOf(user.getCreatedAt() != null ? user.getCreatedAt() : LocalDateTime.now()));
            ps.setString(9, user.getEmail()); // may be null
            // Set limits with defaults from user object (which are populated from Config)
            ps.setBigDecimal(10, user.getDailyWithdrawalLimit() != null ? user.getDailyWithdrawalLimit() : java.math.BigDecimal.valueOf(10000.00));
            ps.setBigDecimal(11, user.getTransactionLimit() != null ? user.getTransactionLimit() : java.math.BigDecimal.valueOf(5000.00));
            ps.setBigDecimal(12, user.getInterestRate() != null ? user.getInterestRate() : java.math.BigDecimal.ZERO);
            ps.setBoolean(13, user.isActive());

            int rows = ps.executeUpdate();
            System.out.println("[DEBUG AuthDAO] Inserted user, rows affected: " + rows);
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR AuthDAO] Create user failed: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean accountNumberExists(String accountNumber) {
        String sql = "SELECT COUNT(*) FROM users WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Account number check error: " + e.getMessage());
        }
        return false;
    }

    public User getUserByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM users WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = mapResultSetToUser(rs);
                    // Remove sensitive passwordHash for view
                    user.setPasswordHash(null);
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Get user by account error: " + e.getMessage());
        }
        return null;
    }

    public boolean updateAdminPassword(String username, String newHash) {
        String sql = "UPDATE admin_info SET Admin_Password = ? WHERE Admin_Name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update admin password error: " + e.getMessage());
            return false;
        }
    }

    public boolean updateUserPassword(String accountNumber, String newHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setString(2, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update user password error: " + e.getMessage());
            return false;
        }
    }

    public boolean createAdmin(String username, String passwordHash) {
        String sql = "INSERT INTO admin_info (Admin_Name, Admin_Password) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Create admin error: " + e.getMessage());
            return false;
        }
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setAccountNumber(rs.getString("account_number"));
        user.setUserName(rs.getString("user_name"));
        user.setPhoneNumber(rs.getString("phone_number"));
        // Password hash may exist, but let's include it for authentication use
        user.setPasswordHash(rs.getString("password_hash"));
        user.setPinHash(rs.getString("pin_hash"));
        user.setBalance(rs.getBigDecimal("balance"));
        user.setRole(rs.getString("role"));
        user.setEmail(rs.getString("email"));
        user.setActive(rs.getBoolean("is_active"));
        user.setDailyWithdrawalLimit(rs.getBigDecimal("daily_withdrawal_limit"));
        user.setTransactionLimit(rs.getBigDecimal("transaction_limit"));
        user.setInterestRate(rs.getBigDecimal("interest_rate"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }
        return user;
    }

    // ===== Admin Recovery Methods =====

    /**
     * Finds admin by username.
     */
    public Admin getAdminByUsername(String username) {
        String sql = "SELECT Admin_ID, Admin_Name, email FROM admin_info WHERE Admin_Name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Admin admin = new Admin();
                    admin.setId(rs.getInt("Admin_ID"));
                    admin.setUsername(rs.getString("Admin_Name"));
                    admin.setEmail(rs.getString("email"));
                    return admin;
                }
            }
        } catch (SQLException e) {
            System.err.println("Get admin by username error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Updates admin password reset token and expiry.
     */
    public boolean updateAdminResetToken(String username, String token, LocalDateTime expires) {
        String sql = "UPDATE admin_info SET password_reset_token = ?, password_reset_expires = ? WHERE Admin_Name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token);
            ps.setTimestamp(2, Timestamp.valueOf(expires));
            ps.setString(3, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update admin reset token error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Finds admin by reset token.
     */
    public Admin getAdminByResetToken(String token) {
        String sql = "SELECT Admin_ID, Admin_Name, email FROM admin_info WHERE password_reset_token = ? AND password_reset_expires > NOW()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Admin admin = new Admin();
                    admin.setId(rs.getInt("Admin_ID"));
                    admin.setUsername(rs.getString("Admin_Name"));
                    admin.setEmail(rs.getString("email"));
                    return admin;
                }
            }
        } catch (SQLException e) {
            System.err.println("Get admin by reset token error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Finds admin username by email.
     */
    public String findAdminUsernameByEmail(String email) {
        String sql = "SELECT Admin_Name FROM admin_info WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("Admin_Name");
                }
            }
        } catch (SQLException e) {
            System.err.println("Find admin username by email error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Clears admin reset token after use.
     */
    public boolean clearAdminResetToken(String username) {
        String sql = "UPDATE admin_info SET password_reset_token = NULL, password_reset_expires = NULL WHERE Admin_Name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Clear admin reset token error: " + e.getMessage());
            return false;
        }
    }
}
