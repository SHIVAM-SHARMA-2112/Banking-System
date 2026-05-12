package service;

import dao.AccountDAO;
import dao.TransactionDAO;
import model.Transaction;
import model.User;
import util.DBConnection;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Service for transaction-related business logic.
 * Includes retrieving history, generating statements, and recording deposits/withdrawals/transfers.
 */
public class TransactionService {
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final AccountDAO accountDAO = new AccountDAO();

    // ===== Query methods (existing, unchanged) =====

    public List<Transaction> getTransactionsForAccount(String accountNumber) {
        return getTransactionsForAccount(accountNumber, null, null, 0, 0, null);
    }

    public List<Transaction> getTransactionsForAccount(String accountNumber, int limit) {
        return transactionDAO.getRecentTransactions(accountNumber, limit);
    }

    public List<Transaction> getTransactionsForAccount(String accountNumber, LocalDateTime from, LocalDateTime to, int limit, int offset) {
        return getTransactionsForAccount(accountNumber, from, to, limit, offset, null);
    }

    public List<Transaction> getTransactionsForAccount(String accountNumber, LocalDateTime from, LocalDateTime to,
                                                        int limit, int offset, String category) {
        return transactionDAO.getByAccount(accountNumber, from, to, category, limit, offset);
    }

    public int getTransactionCount(String accountNumber, LocalDateTime from, LocalDateTime to) {
        return getTransactionCount(accountNumber, from, to, null);
    }

    public int getTransactionCount(String accountNumber, LocalDateTime from, LocalDateTime to, String category) {
        return transactionDAO.countByAccount(accountNumber, from, to, category);
    }

    public Map<String, Object> getTransactionStats(String accountNumber, LocalDateTime from, LocalDateTime to) {
        return transactionDAO.getTransactionStats(accountNumber, from, to);
    }

    /**
     * Gets daily transaction totals for the last N days for charting.
     * @param days Number of days to retrieve (including today)
     * @return List of maps with keys: date (LocalDate), count (Integer), totalAmount (BigDecimal)
     */
    public List<java.util.Map<String, Object>> getDailyTransactionTotals(int days) {
        return transactionDAO.getDailyTransactionTotals(days);
    }

    /**
     * Gets overall system-wide transaction statistics (all time, all accounts).
     */
    public Map<String, Object> getOverallTransactionStats() {
        return transactionDAO.getTransactionStats(null, null, null);
    }

    // ===== New enhanced methods =====

    /**
     * Records a deposit with optional metadata (category, notes, IP, user agent).
     */
    public boolean recordDeposit(String accountNumber, BigDecimal amount, String description,
                                 String category, String notes, String ipAddress, String userAgent) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Lock account to get current balance and update
            String lockSql = "SELECT balance, is_active FROM users WHERE account_number = ? FOR UPDATE";
            BigDecimal currentBalance;
            boolean isActive;
            try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                ps.setString(1, accountNumber);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    return false;
                }
                currentBalance = rs.getBigDecimal("balance");
                isActive = rs.getBoolean("is_active");
            }
            if (!isActive) {
                conn.rollback();
                return false;
            }

            BigDecimal newBalance = currentBalance.add(amount);
            String updateSql = "UPDATE users SET balance = ? WHERE account_number = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, newBalance);
                ps.setString(2, accountNumber);
                int rows = ps.executeUpdate();
                if (rows != 1) {
                    conn.rollback();
                    return false;
                }
            }

            // Build transaction
            Transaction tx = new Transaction();
            tx.setAccountNumber(accountNumber);
            tx.setType("DEPOSIT");
            tx.setAmount(amount);
            tx.setBalanceAfter(newBalance);
            tx.setDescription(description != null ? description : "Deposit");
            tx.setCategory(category);
            tx.setNotes(notes);
            tx.setIpAddress(ipAddress);
            tx.setUserAgent(userAgent);
            tx.setCreatedAt(LocalDateTime.now());

            // Insert transaction
            String insertSql = "INSERT INTO transactions (account_number, type, amount, balance_after, description, created_at, " +
                               "category, ip_address, user_agent, notes) VALUES (?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, tx.getAccountNumber());
                ps.setString(2, tx.getType());
                ps.setBigDecimal(3, tx.getAmount());
                ps.setBigDecimal(4, tx.getBalanceAfter());
                ps.setString(5, tx.getDescription());
                ps.setTimestamp(6, Timestamp.valueOf(tx.getCreatedAt()));
                ps.setString(7, tx.getCategory());
                ps.setString(8, tx.getIpAddress());
                ps.setString(9, tx.getUserAgent());
                ps.setString(10, tx.getNotes());
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { /* ignore */ }
            }
        }
    }

    /**
     * Records a withdrawal with limits and optional metadata.
     * Checks daily and transaction limits, balances, active status.
     */
    public boolean recordWithdrawal(String accountNumber, BigDecimal amount, String description,
                                    String category, String notes, String ipAddress, String userAgent) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Lock account row
            String lockSql = "SELECT * FROM users WHERE account_number = ? FOR UPDATE";
            User user;
            try (PreparedStatement ps = conn.prepareStatement(lockSql)) {
                ps.setString(1, accountNumber);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    return false;
                }
                user = accountDAO.mapToUser(rs);
            }

            // Check active
            if (!user.isActive()) {
                conn.rollback();
                return false;
            }

            // Check transaction limit
            if (amount.compareTo(user.getTransactionLimit()) > 0) {
                conn.rollback();
                return false;
            }

            // Check daily outgoing limit (withdrawals + transfers)
            double dailyOutgoing = getDailyOutgoingTotal(conn, accountNumber);
            BigDecimal projectedTotal = BigDecimal.valueOf(dailyOutgoing).add(amount);
            if (projectedTotal.compareTo(user.getDailyWithdrawalLimit()) > 0) {
                conn.rollback();
                return false;
            }

            // Check sufficient balance
            if (amount.compareTo(user.getBalance()) > 0) {
                conn.rollback();
                return false;
            }

            // Update balance
            BigDecimal newBalance = user.getBalance().subtract(amount);
            String updateSql = "UPDATE users SET balance = ? WHERE account_number = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, newBalance);
                ps.setString(2, accountNumber);
                int rows = ps.executeUpdate();
                if (rows != 1) {
                    conn.rollback();
                    return false;
                }
            }

            // Record transaction
            Transaction tx = new Transaction();
            tx.setAccountNumber(accountNumber);
            tx.setType("WITHDRAW");
            tx.setAmount(amount);
            tx.setBalanceAfter(newBalance);
            tx.setDescription(description != null ? description : "Withdrawal");
            tx.setCategory(category);
            tx.setNotes(notes);
            tx.setIpAddress(ipAddress);
            tx.setUserAgent(userAgent);
            tx.setCreatedAt(LocalDateTime.now());

            String insertSql = "INSERT INTO transactions (account_number, type, amount, balance_after, description, created_at, " +
                               "category, ip_address, user_agent, notes) VALUES (?,?,?,?,?,?,?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setString(1, tx.getAccountNumber());
                ps.setString(2, tx.getType());
                ps.setBigDecimal(3, tx.getAmount());
                ps.setBigDecimal(4, tx.getBalanceAfter());
                ps.setString(5, tx.getDescription());
                ps.setTimestamp(6, Timestamp.valueOf(tx.getCreatedAt()));
                ps.setString(7, tx.getCategory());
                ps.setString(8, tx.getIpAddress());
                ps.setString(9, tx.getUserAgent());
                ps.setString(10, tx.getNotes());
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try { conn.setAutoCommit(true); conn.close(); } catch (SQLException e) { /* ignore */ }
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
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double total = rs.getDouble("total");
                return rs.wasNull() ? 0.0 : total;
            }
        }
        return 0.0;
    }

    // ===== Statement generation =====

    /**
     * Generates an account statement for a date range.
     *
     * @param accountNumber Account number
     * @param from Start date (inclusive)
     * @param to End date (inclusive)
     * @return StatementData containing transactions, beginning balance, ending balance, and totals
     */
    public StatementData generateStatement(String accountNumber, LocalDateTime from, LocalDateTime to) {
        List<Transaction> transactions = transactionDAO.getStatement(accountNumber, from, to);
        Double beginningBalance = transactionDAO.getBeginningBalance(accountNumber, from);
        Double endingBalance = null;
        BigDecimal totalDeposits = BigDecimal.ZERO;
        BigDecimal totalWithdrawals = BigDecimal.ZERO;
        BigDecimal totalTransfers = BigDecimal.ZERO;

        if (!transactions.isEmpty()) {
            endingBalance = transactions.get(transactions.size() - 1).getBalanceAfter().doubleValue();
            for (Transaction tx : transactions) {
                BigDecimal amt = tx.getAmount();
                if ("DEPOSIT".equals(tx.getType())) {
                    totalDeposits = totalDeposits.add(amt);
                } else if ("WITHDRAW".equals(tx.getType())) {
                    totalWithdrawals = totalWithdrawals.add(amt);
                } else if ("TRANSFER".equals(tx.getType())) {
                    totalTransfers = totalTransfers.add(amt);
                }
            }
        } else {
            // No transactions in period, beginning = ending = current balance (if no tx before)
            if (beginningBalance == null) {
                beginningBalance = accountDAO.getBalance(accountNumber);
            }
            endingBalance = beginningBalance;
        }

        return new StatementData(accountNumber, from, to, beginningBalance, endingBalance,
                totalDeposits, totalWithdrawals, totalTransfers, transactions);
    }

    /**
     * Data holder for account statement.
     */
    public static class StatementData {
        private final String accountNumber;
        private final LocalDateTime from;
        private final LocalDateTime to;
        private final Double beginningBalance;
        private final Double endingBalance;
        private final BigDecimal totalDeposits;
        private final BigDecimal totalWithdrawals;
        private final BigDecimal totalTransfers;
        private final List<Transaction> transactions;

        public StatementData(String accountNumber, LocalDateTime from, LocalDateTime to,
                             Double beginningBalance, Double endingBalance,
                             BigDecimal totalDeposits, BigDecimal totalWithdrawals, BigDecimal totalTransfers,
                             List<Transaction> transactions) {
            this.accountNumber = accountNumber;
            this.from = from;
            this.to = to;
            this.beginningBalance = beginningBalance;
            this.endingBalance = endingBalance;
            this.totalDeposits = totalDeposits;
            this.totalWithdrawals = totalWithdrawals;
            this.totalTransfers = totalTransfers;
            this.transactions = transactions;
        }

        // Getters
        public String getAccountNumber() { return accountNumber; }
        public LocalDateTime getFrom() { return from; }
        public LocalDateTime getTo() { return to; }
        public Double getBeginningBalance() { return beginningBalance; }
        public Double getEndingBalance() { return endingBalance; }
        public BigDecimal getTotalDeposits() { return totalDeposits; }
        public BigDecimal getTotalWithdrawals() { return totalWithdrawals; }
        public BigDecimal getTotalTransfers() { return totalTransfers; }
        public List<Transaction> getTransactions() { return transactions; }
    }
}
