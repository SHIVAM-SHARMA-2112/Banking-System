package dao;

import model.Transaction;
import util.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Data Access Object for transaction history.
 * Records deposits, withdrawals, transfers, interest, and other financial operations.
 */
public class TransactionDAO {

    // Column names for new fields
    private static final String COL_CATEGORY = "category";
    private static final String COL_REFERENCE_NUMBER = "reference_number";
    private static final String COL_RELATED_ACCOUNT = "related_account";
    private static final String COL_NOTES = "notes";
    private static final String COL_IP_ADDRESS = "ip_address";
    private static final String COL_USER_AGENT = "user_agent";

    /**
     * Inserts a new transaction record.
     *
     * @param transaction Transaction object (balance_after should be set)
     * @return true if successful, false otherwise
     */
    public boolean insertTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (account_number, type, amount, balance_after, description, created_at, " +
                     "category, reference_number, related_account, notes, ip_address, user_agent) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, transaction.getAccountNumber());
            ps.setString(2, transaction.getType());
            ps.setBigDecimal(3, transaction.getAmount());
            ps.setBigDecimal(4, transaction.getBalanceAfter());
            ps.setString(5, transaction.getDescription());
            ps.setTimestamp(6, Timestamp.valueOf(transaction.getCreatedAt() != null ? transaction.getCreatedAt() : LocalDateTime.now()));
            ps.setString(7, transaction.getCategory());
            ps.setString(8, transaction.getReferenceNumber());
            ps.setString(9, transaction.getRelatedAccount());
            ps.setString(10, transaction.getNotes());
            ps.setString(11, transaction.getIpAddress());
            ps.setString(12, transaction.getUserAgent());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        transaction.setId(keys.getLong(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Insert transaction error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves transactions for a specific account, optionally filtered by date range and category.
     *
     * @param accountNumber Account number
     * @param startDate Start date (inclusive), may be null
     * @param endDate End date (inclusive), may be null
     * @param limit Maximum number of results (0 = no limit)
     * @param offset Offset for pagination
     * @return List of Transaction objects ordered by date descending
     */
    public List<Transaction> getByAccount(String accountNumber, LocalDateTime startDate, LocalDateTime endDate, int limit, int offset) {
        return getByAccount(accountNumber, startDate, endDate, null, limit, offset);
    }

    /**
     * Overloaded: with category filter.
     */
    public List<Transaction> getByAccount(String accountNumber, LocalDateTime startDate, LocalDateTime endDate,
                                           String category, int limit, int offset) {
        List<Transaction> transactions = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT * FROM transactions WHERE account_number = ?"
        );
        List<Object> params = new ArrayList<>();
        params.add(accountNumber);

        if (startDate != null) {
            sql.append(" AND created_at >= ?");
            params.add(Timestamp.valueOf(startDate));
        }
        if (endDate != null) {
            sql.append(" AND created_at <= ?");
            params.add(Timestamp.valueOf(endDate));
        }
        if (category != null && !category.isEmpty()) {
            sql.append(" AND category = ?");
            params.add(category);
        }

        sql.append(" ORDER BY created_at DESC");
        if (limit > 0) {
            sql.append(" LIMIT ? OFFSET ?");
            params.add(limit);
            params.add(offset);
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get transactions error: " + e.getMessage());
        }
        return transactions;
    }

    /**
     * Finds a transaction by its reference number.
     *
     * @param reference Reference number
     * @return List of matching transactions (should be 0 or 1)
     */
    public List<Transaction> getByReference(String reference) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE reference_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, reference);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapResultSetToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get by reference error: " + e.getMessage());
        }
        return list;
    }

    /**
     * Retrieves recent transactions for an account.
     *
     * @param accountNumber Account number
     * @param limit Number of recent transactions
     * @return List of recent transactions
     */
    public List<Transaction> getRecentTransactions(String accountNumber, int limit) {
        return getByAccount(accountNumber, null, null, limit, 0);
    }

    /**
     * Counts total transactions for an account (for pagination).
     */
    public int countByAccount(String accountNumber, LocalDateTime startDate, LocalDateTime endDate) {
        return countByAccount(accountNumber, startDate, endDate, null);
    }

    /**
     * Counts with optional category filter.
     */
    public int countByAccount(String accountNumber, LocalDateTime startDate, LocalDateTime endDate, String category) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) as cnt FROM transactions WHERE account_number = ?"
        );
        List<Object> params = new ArrayList<>();
        params.add(accountNumber);

        if (startDate != null) {
            sql.append(" AND created_at >= ?");
            params.add(Timestamp.valueOf(startDate));
        }
        if (endDate != null) {
            sql.append(" AND created_at <= ?");
            params.add(Timestamp.valueOf(endDate));
        }
        if (category != null && !category.isEmpty()) {
            sql.append(" AND category = ?");
            params.add(category);
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("cnt");
                }
            }
        } catch (SQLException e) {
            System.err.println("Count transactions error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Generates a statement for an account within a date range.
     * Includes beginning balance, ending balance, and all transactions.
     *
     * @param accountNumber Account number
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return List of transactions ordered by date ASC (for statement)
     */
    public List<Transaction> getStatement(String accountNumber, LocalDateTime startDate, LocalDateTime endDate) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_number = ? AND created_at >= ? AND created_at <= ? ORDER BY created_at ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ps.setTimestamp(2, Timestamp.valueOf(startDate));
            ps.setTimestamp(3, Timestamp.valueOf(endDate));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get statement error: " + e.getMessage());
        }
        return transactions;
    }

    /**
     * Gets daily transaction totals for charting (last N days).
     * Returns list of maps with keys: date (LocalDate), count, total_amount
     *
     * @param days Number of days to look back (including today)
     * @return List of daily aggregates ordered by date ascending
     */
    public List<java.util.Map<String, Object>> getDailyTransactionTotals(int days) {
        List<java.util.Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT DATE(created_at) as tx_date, " +
                     "COUNT(*) as tx_count, " +
                     "SUM(amount) as total_amount " +
                     "FROM transactions " +
                     "WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL ? DAY) " +
                     "GROUP BY DATE(created_at) " +
                     "ORDER BY tx_date ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.util.Map<String, Object> day = new java.util.HashMap<>();
                    day.put("date", rs.getDate("tx_date").toLocalDate());
                    day.put("count", rs.getInt("tx_count"));
                    day.put("totalAmount", rs.getBigDecimal("total_amount"));
                    result.add(day);
                }
            }
        } catch (SQLException e) {
            System.err.println("Get daily transaction totals error: " + e.getMessage());
        }
        return result;
    }

    /**
     * Calculates balance before the first transaction in the statement period.
     * Used for beginning balance.
     */
    public Double getBeginningBalance(String accountNumber, LocalDateTime startDate) {
        String sql = "SELECT balance_after FROM transactions WHERE account_number = ? AND created_at < ? ORDER BY created_at DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, accountNumber);
            ps.setTimestamp(2, Timestamp.valueOf(startDate));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("balance_after");
                }
            }
        } catch (SQLException e) {
            System.err.println("Get beginning balance error: " + e.getMessage());
        }
        // No prior transactions, beginning balance is 0
        return 0.0;
    }

    /**
     * Gets summary statistics for transactions (for admin analytics).
     *
     * @param accountNumber Account number (null for all accounts)
     * @param startDate Start date (nullable)
     * @param endDate End date (nullable)
     * @return Map with keys: total_deposits, total_withdrawals, total_transfers, transaction_count
     */
    public java.util.Map<String, Object> getTransactionStats(String accountNumber, LocalDateTime startDate, LocalDateTime endDate) {
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        StringBuilder sql = new StringBuilder(
                "SELECT " +
                "  SUM(CASE WHEN type = 'DEPOSIT' THEN amount ELSE 0 END) as total_deposits, " +
                "  SUM(CASE WHEN type = 'WITHDRAW' THEN amount ELSE 0 END) as total_withdrawals, " +
                "  SUM(CASE WHEN type = 'TRANSFER' THEN amount ELSE 0 END) as total_transfers, " +
                "  COUNT(*) as transaction_count " +
                "FROM transactions WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (accountNumber != null) {
            sql.append(" AND account_number = ?");
            params.add(accountNumber);
        }
        if (startDate != null) {
            sql.append(" AND created_at >= ?");
            params.add(Timestamp.valueOf(startDate));
        }
        if (endDate != null) {
            sql.append(" AND created_at <= ?");
            params.add(Timestamp.valueOf(endDate));
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.put("total_deposits", rs.getBigDecimal("total_deposits"));
                    stats.put("total_withdrawals", rs.getBigDecimal("total_withdrawals"));
                    stats.put("total_transfers", rs.getBigDecimal("total_transfers"));
                    stats.put("transaction_count", rs.getInt("transaction_count"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Get transaction stats error: " + e.getMessage());
        }
        return stats;
    }

    /**
     * Maps a ResultSet row to Transaction object, including new fields.
     */
    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getLong("id"));
        t.setAccountNumber(rs.getString("account_number"));
        t.setType(rs.getString("type"));
        t.setAmount(rs.getBigDecimal("amount"));
        t.setBalanceAfter(rs.getBigDecimal("balance_after"));
        t.setDescription(rs.getString("description"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            t.setCreatedAt(ts.toLocalDateTime());
        }
        // New fields
        t.setCategory(rs.getString(COL_CATEGORY));
        t.setReferenceNumber(rs.getString(COL_REFERENCE_NUMBER));
        t.setRelatedAccount(rs.getString(COL_RELATED_ACCOUNT));
        t.setNotes(rs.getString(COL_NOTES));
        t.setIpAddress(rs.getString(COL_IP_ADDRESS));
        t.setUserAgent(rs.getString(COL_USER_AGENT));
        return t;
    }
}
