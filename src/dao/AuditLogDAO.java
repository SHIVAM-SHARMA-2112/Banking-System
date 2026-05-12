package dao;

import model.AuditLog;
import util.DBConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

/**
 * DAO for admin audit log.
 * Insert-only; no update or delete operations permitted.
 */
public class AuditLogDAO {

    /**
     * Inserts a new audit log entry.
     *
     * @param log AuditLog object (id will be generated)
     * @return true if successful, false otherwise
     */
    public boolean insertAuditLog(AuditLog log) {
        String sql = "INSERT INTO admin_audit_log (admin_id, admin_name, action, target_type, target_id, details, ip_address) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (log.getAdminId() != null) {
                ps.setInt(1, log.getAdminId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, log.getAdminName());
            ps.setString(3, log.getAction());
            ps.setString(4, log.getTargetType());
            ps.setString(5, log.getTargetId());
            ps.setString(6, log.getDetails());
            ps.setString(7, log.getIpAddress());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        log.setId(keys.getLong(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Insert audit log error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Retrieves audit logs with optional filters.
     *
     * @param adminName Filter by admin name (partial match, nullable)
     * @param action Filter by action (exact, nullable)
     * @param targetType Filter by target type (nullable)
     * @param startDate Start date (inclusive, nullable)
     * @param endDate End date (inclusive, nullable)
     * @param limit Max results (0 for no limit)
     * @param offset Offset for pagination
     * @return List of AuditLog entries ordered by created_at DESC
     */
    public List<AuditLog> findAudits(String adminName, String action, String targetType,
                                      LocalDateTime startDate, LocalDateTime endDate,
                                      int limit, int offset) {
        List<AuditLog> logs = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM admin_audit_log WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (adminName != null && !adminName.trim().isEmpty()) {
            sql.append(" AND admin_name LIKE ?");
            params.add("%" + adminName + "%");
        }
        if (action != null && !action.trim().isEmpty()) {
            sql.append(" AND action = ?");
            params.add(action);
        }
        if (targetType != null && !targetType.trim().isEmpty()) {
            sql.append(" AND target_type = ?");
            params.add(targetType);
        }
        if (startDate != null) {
            sql.append(" AND created_at >= ?");
            params.add(Timestamp.valueOf(startDate));
        }
        if (endDate != null) {
            sql.append(" AND created_at <= ?");
            params.add(Timestamp.valueOf(endDate));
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
                    logs.add(mapResultSetToAuditLog(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Find audit logs error: " + e.getMessage());
        }
        return logs;
    }

    /**
     * Retrieves the most recent audit log entries.
     *
     * @param limit Maximum number of entries to retrieve
     * @return List of recent AuditLog entries ordered by created_at DESC
     */
    public List<AuditLog> getRecentAuditLogs(int limit) {
        return findAudits(null, null, null, null, null, limit, 0);
    }

    /**
     * Counts audit logs matching filters (for pagination).
     */
    public int countAudits(String adminName, String action, String targetType,
                           LocalDateTime startDate, LocalDateTime endDate) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) as cnt FROM admin_audit_log WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (adminName != null && !adminName.trim().isEmpty()) {
            sql.append(" AND admin_name LIKE ?");
            params.add("%" + adminName + "%");
        }
        if (action != null && !action.trim().isEmpty()) {
            sql.append(" AND action = ?");
            params.add(action);
        }
        if (targetType != null && !targetType.trim().isEmpty()) {
            sql.append(" AND target_type = ?");
            params.add(targetType);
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
                    return rs.getInt("cnt");
                }
            }
        } catch (SQLException e) {
            System.err.println("Count audit logs error: " + e.getMessage());
        }
        return 0;
    }

    /**
     * Maps a ResultSet row to AuditLog.
     */
    private AuditLog mapResultSetToAuditLog(ResultSet rs) throws SQLException {
        AuditLog log = new AuditLog();
        log.setId(rs.getLong("id"));
        int adminId = rs.getInt("admin_id");
        if (!rs.wasNull()) {
            log.setAdminId(adminId);
        }
        log.setAdminName(rs.getString("admin_name"));
        log.setAction(rs.getString("action"));
        log.setTargetType(rs.getString("target_type"));
        log.setTargetId(rs.getString("target_id"));
        log.setDetails(rs.getString("details"));
        log.setIpAddress(rs.getString("ip_address"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) {
            log.setCreatedAt(ts.toLocalDateTime());
        }
        return log;
    }
}
