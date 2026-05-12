package service;

import dao.TransactionDAO;
import model.Transaction;
import model.User;
import util.DBConnection;
import util.PinHasher;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Service for handling account-to-account transfers.
 * Ensures atomicity, validates limits, PIN, and records transactions on both accounts.
 */
public class TransferService {

    /**
     * Result object for transfer operations.
     */
    public static class TransferResult {
        private final boolean success;
        private final String message;
        private final String referenceNumber;
        private final BigDecimal newBalanceFrom;
        private final BigDecimal newBalanceTo;

        public TransferResult(boolean success, String message, String referenceNumber,
                              BigDecimal newBalanceFrom, BigDecimal newBalanceTo) {
            this.success = success;
            this.message = message;
            this.referenceNumber = referenceNumber;
            this.newBalanceFrom = newBalanceFrom;
            this.newBalanceTo = newBalanceTo;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }

        public String getReferenceNumber() {
            return referenceNumber;
        }

        public BigDecimal getNewBalanceFrom() {
            return newBalanceFrom;
        }

        public BigDecimal getNewBalanceTo() {
            return newBalanceTo;
        }
    }

    private final AuthService authService = new AuthService();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    /**
     * Transfers funds from one account to another.
     *
     * @param fromAccount Source account number
     * @param toAccount Destination account number
     * @param amount Amount to transfer (must be > 0)
     * @param description Optional description (may be null)
     * @param pin PIN for authentication
     * @param category Transaction category (optional)
     * @param notes Additional notes (optional)
     * @param ipAddress Client IP address (for audit)
     * @param userAgent Client user agent (for audit)
     * @return TransferResult with outcome
     */
    public TransferResult transfer(String fromAccount, String toAccount, BigDecimal amount,
                                  String description, String pin, String category, String notes,
                                  String ipAddress, String userAgent) {
        if (fromAccount == null || toAccount == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return new TransferResult(false, "Invalid transfer parameters.", null, null, null);
        }
        if (fromAccount.equals(toAccount)) {
            return new TransferResult(false, "Cannot transfer to the same account.", null, null, null);
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Lock both accounts FOR UPDATE to prevent concurrent modifications
            String lockSql = "SELECT * FROM users WHERE account_number = ? FOR UPDATE";
            User fromUser = null;
            User toUser = null;

            try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                ps.setString(1, fromAccount);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        fromUser = mapRowToUser(rs);
                    }
                }
                ps.setString(1, toAccount);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        toUser = mapRowToUser(rs);
                    }
                }
            }

            // Validate accounts exist
            if (fromUser == null) {
                return new TransferResult(false, "Source account not found.", null, null, null);
            }
            if (toUser == null) {
                return new TransferResult(false, "Destination account not found.", null, null, null);
            }

            // Validate active status
            if (!fromUser.isActive()) {
                return new TransferResult(false, "Source account is disabled.", null, null, null);
            }
            if (!toUser.isActive()) {
                return new TransferResult(false, "Destination account is disabled.", null, null, null);
            }

            // Verify PIN (mandatory)
            if (pin == null || !PinHasher.verifyPin(pin, fromUser.getPinHash())) {
                return new TransferResult(false, "Invalid PIN.", null, null, null);
            }

            // Check transaction limit
            if (amount.compareTo(fromUser.getTransactionLimit()) > 0) {
                return new TransferResult(false, "Amount exceeds per-transaction limit of " + fromUser.getTransactionLimit(), null, null, null);
            }

            // Check daily withdrawal limit (withdrawals + transfers)
            double dailyOutgoing = getDailyOutgoingTotal(conn, fromAccount);
            BigDecimal newTotal = BigDecimal.valueOf(dailyOutgoing).add(amount);
            if (newTotal.compareTo(fromUser.getDailyWithdrawalLimit()) > 0) {
                return new TransferResult(false,
                        String.format("Daily limit exceeded. You have transferred/withdrawn $%.2f today. Limit: $%.2f",
                                dailyOutgoing, fromUser.getDailyWithdrawalLimit()),
                        null, null, null);
            }

            // Check sufficient balance
            if (amount.compareTo(fromUser.getBalance()) > 0) {
                return new TransferResult(false, "Insufficient balance.", null, null, null);
            }

            // Compute new balances
            BigDecimal newFromBalance = fromUser.getBalance().subtract(amount);
            BigDecimal newToBalance = toUser.getBalance().add(amount);

            // Update balances
            String updateSql = "UPDATE users SET balance = ? WHERE account_number = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, newFromBalance);
                ps.setString(2, fromAccount);
                int rows1 = ps.executeUpdate();

                ps.setBigDecimal(1, newToBalance);
                ps.setString(2, toAccount);
                int rows2 = ps.executeUpdate();

                if (rows1 != 1 || rows2 != 1) {
                    conn.rollback();
                    return new TransferResult(false, "Balance update failed.", null, null, null);
                }
            }

            // Generate reference number
            String reference = ReferenceNumberGenerator.generate(transactionDAO);

            // Record transaction for FROM account (negative)
            Transaction txFrom = new Transaction();
            txFrom.setAccountNumber(fromAccount);
            txFrom.setType("TRANSFER");
            txFrom.setAmount(amount.negate());
            txFrom.setBalanceAfter(newFromBalance);
            txFrom.setDescription(description != null ? "Transfer to " + toAccount + ": " + description : "Transfer to " + toAccount);
            txFrom.setCategory(category);
            txFrom.setReferenceNumber(reference);
            txFrom.setRelatedAccount(toAccount);
            txFrom.setNotes(notes);
            txFrom.setIpAddress(ipAddress);
            txFrom.setUserAgent(userAgent);
            txFrom.setCreatedAt(LocalDateTime.now());

            // Record transaction for TO account (positive)
            Transaction txTo = new Transaction();
            txTo.setAccountNumber(toAccount);
            txTo.setType("TRANSFER");
            txTo.setAmount(amount);
            txTo.setBalanceAfter(newToBalance);
            txTo.setDescription(description != null ? "Transfer from " + fromAccount + ": " + description : "Transfer from " + fromAccount);
            txTo.setCategory(category);
            txTo.setReferenceNumber(reference);
            txTo.setRelatedAccount(fromAccount);
            txTo.setNotes(notes);
            txTo.setIpAddress(ipAddress);
            txTo.setUserAgent(userAgent);
            txTo.setCreatedAt(LocalDateTime.now());

            // Insert both transactions using the same connection
            String insertTx = "INSERT INTO transactions (account_number, type, amount, balance_after, description, created_at, " +
                              "category, reference_number, related_account, notes, ip_address, user_agent) " +
                              "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertTx, Statement.RETURN_GENERATED_KEYS)) {
                // FROM
                setTransactionParams(ps, txFrom);
                ps.executeUpdate();

                // TO
                ps.clearParameters();
                setTransactionParams(ps, txTo);
                ps.executeUpdate();
            }

            conn.commit();
            return new TransferResult(true, "Transfer completed successfully.", reference, newFromBalance, newToBalance);

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { /* ignored */ }
            }
            System.err.println("Transfer error: " + e.getMessage());
            return new TransferResult(false, "Transfer failed due to a system error.", null, null, null);
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { /* ignored */ }
            }
        }
    }

    /**
     * Calculates total outgoing (withdrawals + transfers) for an account today.
     */
    private double getDailyOutgoingTotal(Connection conn, String accountNumber) throws SQLException {
        String sql = "SELECT SUM(amount) as total FROM transactions WHERE account_number = ? AND type IN ('WITHDRAW','TRANSFER') AND DATE(created_at) = CURDATE()";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double total = rs.getDouble("total");
                    return rs.wasNull() ? 0.0 : total;
                }
            }
        }
        return 0.0;
    }

    /**
     * Maps a ResultSet row to a User object (minimal fields needed for transfer).
     */
    private User mapRowToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setAccountNumber(rs.getString("account_number"));
        user.setUserName(rs.getString("user_name"));
        user.setBalance(rs.getBigDecimal("balance"));
        user.setPinHash(rs.getString("pin_hash"));
        user.setDailyWithdrawalLimit(rs.getBigDecimal("daily_withdrawal_limit"));
        user.setTransactionLimit(rs.getBigDecimal("transaction_limit"));
        user.setActive(rs.getBoolean("is_active"));
        // We don't need other fields for transfer
        return user;
    }

    /**
     * Helper to set parameters for transaction insert.
     */
    private void setTransactionParams(PreparedStatement ps, Transaction tx) throws SQLException {
        ps.setString(1, tx.getAccountNumber());
        ps.setString(2, tx.getType());
        ps.setBigDecimal(3, tx.getAmount());
        ps.setBigDecimal(4, tx.getBalanceAfter());
        ps.setString(5, tx.getDescription());
        ps.setTimestamp(6, Timestamp.valueOf(tx.getCreatedAt()));
        ps.setString(7, tx.getCategory());
        ps.setString(8, tx.getReferenceNumber());
        ps.setString(9, tx.getRelatedAccount());
        ps.setString(10, tx.getNotes());
        ps.setString(11, tx.getIpAddress());
        ps.setString(12, tx.getUserAgent());
    }
}
