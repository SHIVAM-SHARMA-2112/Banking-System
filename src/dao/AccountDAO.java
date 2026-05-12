package dao;

import model.AuditLog;
import model.ScheduledTransfer;
import model.User;
import util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for account operations.
 * Handles balance inquiries, deposits, withdrawals, account management, limits, and scheduled transfers.
 */
public class AccountDAO {
    // Column name constants for reuse
    private static final String COL_PIN_HASH = "pin_hash";
    private static final String COL_DAILY_WITHDRAWAL_LIMIT = "daily_withdrawal_limit";
    private static final String COL_TRANSACTION_LIMIT = "transaction_limit";
    private static final String COL_INTEREST_RATE = "interest_rate";
    private static final String COL_EMAIL = "email";
    private static final String COL_IS_ACTIVE = "is_active";
    private static final String COL_PASSWORD_RESET_TOKEN = "password_reset_token";
    private static final String COL_PASSWORD_RESET_EXPIRES = "password_reset_expires";

    /**
     * Retrieves all user accounts (for admin view).
     *
     * @return List of User objects (password hash removed for security)
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY account_number";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                User user = mapToUser(rs);
                user.setPasswordHash(null); // remove sensitive data
                users.add(user);
            }
        } catch (SQLException e) {
            System.err.println("Get all users error: " + e.getMessage());
        }
        return users;
    }

    /**
     * Finds a user by account number.
     *
     * @param accountNumber Account number
     * @return User object or null if not found
     */
    public User findByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM users WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = mapToUser(rs);
                    // For common lookup, mask password hash; keep pinHash
                    user.setPasswordHash(null);
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Find by account number error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Finds a user by email address.
     *
     * @param email Email address
     * @return User object or null if not found
     */
    public User findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = mapToUser(rs);
                    user.setPasswordHash(null);
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Find by email error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Gets the balance for a given account number.
     *
     * @param accountNumber Account number
     * @return Balance or null if account not found
     */
    public Double getBalance(String accountNumber) {
        String sql = "SELECT balance FROM users WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("balance");
                }
            }
        } catch (SQLException e) {
            System.err.println("Get balance error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Updates the balance for an account.
     *
     * @param accountNumber Account number
     * @param newBalance New balance amount
     * @return true if successful, false otherwise
     */
    public boolean updateBalance(String accountNumber, Double newBalance) {
        String sql = "UPDATE users SET balance = ? WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, java.math.BigDecimal.valueOf(newBalance));
            ps.setString(2, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update balance error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deposits an amount into an account.
     *
     * @param accountNumber Account number
     * @param amount Amount to deposit (must be > 0)
     * @return true if successful, false otherwise
     */
    public boolean deposit(String accountNumber, Double amount) {
        String sql = "UPDATE users SET balance = balance + ? WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, java.math.BigDecimal.valueOf(amount));
            ps.setString(2, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Deposit error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Withdraws an amount from an account if sufficient balance.
     *
     * @param accountNumber Account number
     * @param amount Amount to withdraw (must be > 0)
     * @return true if successful, false otherwise (insufficient or error)
     */
    public boolean withdraw(String accountNumber, Double amount) {
        String checkSql = "SELECT balance FROM users WHERE account_number = ? FOR UPDATE";
        String updateSql = "UPDATE users SET balance = balance - ? WHERE account_number = ? AND balance >= ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql);
                 PreparedStatement updatePs = conn.prepareStatement(updateSql)) {

                checkPs.setString(1, accountNumber);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        double currentBalance = rs.getDouble("balance");
                        if (currentBalance >= amount) {
                            updatePs.setBigDecimal(1, java.math.BigDecimal.valueOf(amount));
                            updatePs.setString(2, accountNumber);
                            updatePs.setBigDecimal(3, java.math.BigDecimal.valueOf(amount));
                            int rows = updatePs.executeUpdate();
                            conn.commit();
                            return rows > 0;
                        } else {
                            conn.rollback();
                            return false; // insufficient
                        }
                    } else {
                        conn.rollback();
                        return false; // account not found
                    }
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Withdraw error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes an account by account number.
     *
     * @param accountNumber Account number to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteAccount(String accountNumber) {
        String sql = "DELETE FROM users WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete account error: " + e.getMessage());
            return false;
        }
    }


    /**
     * Gets total balance of all accounts combined.
     *
     * @return Total balance
     */
    public Double getTotalBankBalance() {
        String sql = "SELECT SUM(balance) as total FROM users";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            System.err.println("Get total balance error: " + e.getMessage());
        }
        return 0.0;
    }

    // ===== New methods for v2.0 =====

    /**
     * Sets the PIN hash for a user.
     *
     * @param accountNumber Account number
     * @param pinHash Hashed PIN
     * @return true if successful
     */
    public boolean setPinHash(String accountNumber, String pinHash) {
        String sql = "UPDATE users SET pin_hash = ? WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pinHash);
            ps.setString(2, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Set PIN hash error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets the PIN hash for a user.
     *
     * @param accountNumber Account number
     * @return PIN hash or null if not set
     */
    public String getPinHash(String accountNumber) {
        String sql = "SELECT pin_hash FROM users WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("pin_hash");
                }
            }
        } catch (SQLException e) {
            System.err.println("Get PIN hash error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Updates account limits and interest rate.
     *
     * @param accountNumber Account number
     * @param dailyWithdrawalLimit Daily withdrawal limit
     * @param transactionLimit Per-transaction limit
     * @param interestRate Annual interest rate (decimal)
     * @return true if successful
     */
    public boolean updateAccountLimits(String accountNumber, Double dailyWithdrawalLimit,
                                        Double transactionLimit, Double interestRate) {
        String sql = "UPDATE users SET daily_withdrawal_limit = ?, transaction_limit = ?, interest_rate = ? WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBigDecimal(1, java.math.BigDecimal.valueOf(dailyWithdrawalLimit));
            ps.setBigDecimal(2, java.math.BigDecimal.valueOf(transactionLimit));
            ps.setBigDecimal(3, java.math.BigDecimal.valueOf(interestRate));
            ps.setString(4, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update account limits error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets the total withdrawn by an account today.
     *
     * @param accountNumber Account number
     * @return Sum of withdrawal amounts for today, 0 if none
     */
    public Double getDailyWithdrawalTotal(String accountNumber) {
        String sql = "SELECT SUM(amount) as total FROM transactions " +
                     "WHERE account_number = ? AND type = 'WITHDRAW' " +
                     "AND DATE(created_at) = CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double total = rs.getDouble("total");
                    return rs.wasNull() ? 0.0 : total;
                }
            }
        } catch (SQLException e) {
            System.err.println("Get daily withdrawal total error: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Gets the total withdrawn by an account on a specific date.
     *
     * @param accountNumber Account number
     * @param date The date (LocalDate)
     * @return Sum of withdrawal amounts for that date
     */
    public Double getWithdrawalTotalForDate(String accountNumber, LocalDate date) {
        String sql = "SELECT SUM(amount) as total FROM transactions " +
                     "WHERE account_number = ? AND type = 'WITHDRAW' " +
                     "AND DATE(created_at) = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ps.setDate(2, java.sql.Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double total = rs.getDouble("total");
                    return rs.wasNull() ? 0.0 : total;
                }
            }
        } catch (SQLException e) {
            System.err.println("Get withdrawal total for date error: " + e.getMessage());
        }
        return 0.0;
    }

    /**
     * Updates password reset token for a user.
     *
     * @param accountNumber Account number
     * @param token Reset token (hashed)
     * @param expires Expiration datetime
     * @return true if successful
     */
    public boolean updatePasswordResetToken(String accountNumber, String token, LocalDateTime expires) {
        String sql = "UPDATE users SET password_reset_token = ?, password_reset_expires = ? WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, token);
            ps.setTimestamp(2, Timestamp.valueOf(expires));
            ps.setString(3, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update password reset token error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Clears password reset token (after use or expiry).
     *
     * @param accountNumber Account number
     * @return true if successful
     */
    public boolean clearPasswordResetToken(String accountNumber) {
        String sql = "UPDATE users SET password_reset_token = NULL, password_reset_expires = NULL WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Clear password reset token error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Finds a user by password reset token (only if token is not expired).
     *
     * @param token Reset token
     * @return User object or null if not found or expired
     */
    public User findByPasswordResetToken(String token) {
        String sql = "SELECT * FROM users WHERE password_reset_token = ? AND password_reset_expires > NOW()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = mapToUser(rs);
                    user.setPasswordHash(null); // do not expose password
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Find by reset token error: " + e.getMessage());
        }
        return null;
    }

    /**
     * Updates user profile information (email, phone).
     *
     * @param accountNumber Account number
     * @param email Email address (may be null)
     * @param phoneNumber Phone number (may be null)
     * @return true if successful
     */
    public boolean updateUserProfile(String accountNumber, String email, String phoneNumber) {
        String sql = "UPDATE users SET email = ?, phone_number = ? WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, phoneNumber);
            ps.setString(3, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update user profile error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Sets account active status (soft delete/disable).
     *
     * @param accountNumber Account number
     * @param active true to enable, false to disable
     * @return true if successful
     */
    public boolean setActive(String accountNumber, boolean active) {
        String sql = "UPDATE users SET is_active = ? WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, active);
            ps.setString(2, accountNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Set active status error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets a user with all fields (including pinHash, limits, etc.).
     * Used for transaction processing and profile management.
     *
     * @param accountNumber Account number
     * @return Full User object or null
     */
    public User findFullByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM users WHERE account_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapToUser(rs); // keep all fields
                }
            }
        } catch (SQLException e) {
            System.err.println("Find full user error: " + e.getMessage());
        }
        return null;
    }

    // ===== Scheduled Transfer DAO methods =====

    /**
     * Creates a scheduled transfer.
     *
     * @param st ScheduledTransfer object
     * @return true if successful
     */
    public boolean createScheduledTransfer(ScheduledTransfer st) {
        String sql = "INSERT INTO scheduled_transfers (from_account, to_account, amount, frequency, next_execution, description, is_active) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, st.getFromAccount());
            ps.setString(2, st.getToAccount());
            ps.setBigDecimal(3, st.getAmount());
            ps.setString(4, st.getFrequency());
            ps.setDate(5, java.sql.Date.valueOf(st.getNextExecution()));
            ps.setString(6, st.getDescription());
            ps.setBoolean(7, st.isActive());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        st.setId(keys.getLong(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Create scheduled transfer error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gets all scheduled transfers for a specific account (either as sender or receiver).
     *
     * @param accountNumber Account number
     * @return List of ScheduledTransfer
     */
    public List<ScheduledTransfer> getScheduledTransfersForAccount(String accountNumber) {
        List<ScheduledTransfer> list = new ArrayList<>();
        String sql = "SELECT * FROM scheduled_transfers WHERE from_account = ? OR to_account = ? ORDER BY next_execution ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ps.setString(2, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapToScheduledTransfer(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get scheduled transfers error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Gets all due scheduled transfers (next_execution <= today and active).
     *
     * @param date The date to check against (usually today)
     * @return List of due scheduled transfers
     */
    public List<ScheduledTransfer> getDueScheduledTransfers(LocalDate date) {
        List<ScheduledTransfer> list = new ArrayList<>();
        String sql = "SELECT * FROM scheduled_transfers WHERE is_active = TRUE AND next_execution <= ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapToScheduledTransfer(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get due scheduled transfers error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Updates a scheduled transfer's next execution date and last executed timestamp.
     *
     * @param id Scheduled transfer ID
     * @param nextExecution New next execution date
     * @param lastExecuted Last execution timestamp
     * @return true if successful
     */
    public boolean updateScheduledTransferExecution(long id, LocalDate nextExecution, LocalDateTime lastExecuted) {
        String sql = "UPDATE scheduled_transfers SET next_execution = ?, last_executed = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, java.sql.Date.valueOf(nextExecution));
            ps.setTimestamp(2, Timestamp.valueOf(lastExecuted));
            ps.setLong(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update scheduled transfer execution error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes (deactivates) a scheduled transfer.
     *
     * @param id Scheduled transfer ID
     * @return true if successful
     */
    public boolean deleteScheduledTransfer(long id) {
        String sql = "DELETE FROM scheduled_transfers WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete scheduled transfer error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Maps a ResultSet row to a User object, including all new fields.
     */
    public User mapToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setAccountNumber(rs.getString("account_number"));
        user.setUserName(rs.getString("user_name"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setPinHash(rs.getString(COL_PIN_HASH));
        user.setBalance(rs.getBigDecimal("balance"));
        user.setDailyWithdrawalLimit(rs.getBigDecimal(COL_DAILY_WITHDRAWAL_LIMIT));
        user.setTransactionLimit(rs.getBigDecimal(COL_TRANSACTION_LIMIT));
        user.setInterestRate(rs.getBigDecimal(COL_INTEREST_RATE));
        user.setEmail(rs.getString(COL_EMAIL));
        user.setActive(rs.getBoolean(COL_IS_ACTIVE));
        user.setRole(rs.getString("role"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            user.setCreatedAt(ts.toLocalDateTime());
        }
        return user;
    }

    /**
     * Maps a ResultSet row to a ScheduledTransfer object.
     */
    private ScheduledTransfer mapToScheduledTransfer(ResultSet rs) throws SQLException {
        ScheduledTransfer st = new ScheduledTransfer();
        st.setId(rs.getLong("id"));
        st.setFromAccount(rs.getString("from_account"));
        st.setToAccount(rs.getString("to_account"));
        st.setAmount(rs.getBigDecimal("amount"));
        st.setFrequency(rs.getString("frequency"));
        st.setNextExecution(rs.getDate("next_execution").toLocalDate());
        st.setDescription(rs.getString("description"));
        st.setActive(rs.getBoolean("is_active"));
        Timestamp lastExec = rs.getTimestamp("last_executed");
        if (lastExec != null) {
            st.setLastExecuted(lastExec.toLocalDateTime());
        }
        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            st.setCreatedAt(created.toLocalDateTime());
        }
        return st;
    }

}
