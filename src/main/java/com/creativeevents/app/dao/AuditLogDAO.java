package com.creativeevents.app.dao;

import com.creativeevents.app.model.AuditLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public class AuditLogDAO {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<AuditLog> auditLogRowMapper = (rs, rowNum) -> {
        AuditLog log = new AuditLog();
        log.setLogId(rs.getInt("log_id"));
        log.setUserId(rs.getInt("user_id"));
        log.setAction(rs.getString("action"));
        log.setTargetTable(rs.getString("target_table"));
        log.setTargetId(rs.getInt("target_id"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setMessage(rs.getString("message"));
        
        Timestamp ts = rs.getTimestamp("timestamp");
        if (ts != null) {
            log.setTimestamp(ts.toLocalDateTime());
        }
        
        try {
            log.setUserName(rs.getString("user_name"));
        } catch (Exception e) {
            // Optional field
        }
        
        return log;
    };

    public void createLog(Integer userId, String action, String targetTable, Integer targetId, String message, String ipAddress) {
        String sql = "INSERT INTO audit_log (user_id, action, target_table, target_id, message, ip_address) VALUES (?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, userId, action, targetTable, targetId, message, ipAddress);
    }

    public List<AuditLog> findAll() {
        String sql = "SELECT a.*, u.name as user_name FROM audit_log a " +
                "LEFT JOIN users u ON a.user_id = u.user_id " +
                "ORDER BY a.timestamp DESC LIMIT 1000";
        return jdbcTemplate.query(sql, auditLogRowMapper);
    }

    public List<AuditLog> findByUserId(Integer userId) {
        String sql = "SELECT a.*, u.name as user_name FROM audit_log a " +
                "LEFT JOIN users u ON a.user_id = u.user_id " +
                "WHERE a.user_id = ? ORDER BY a.timestamp DESC";
        return jdbcTemplate.query(sql, auditLogRowMapper, userId);
    }

    public List<AuditLog> findByAction(String action) {
        String sql = "SELECT a.*, u.name as user_name FROM audit_log a " +
                "LEFT JOIN users u ON a.user_id = u.user_id " +
                "WHERE a.action = ? ORDER BY a.timestamp DESC";
        return jdbcTemplate.query(sql, auditLogRowMapper, action);
    }
}

