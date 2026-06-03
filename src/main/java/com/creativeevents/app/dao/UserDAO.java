package com.creativeevents.app.dao;

import com.creativeevents.app.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import java.util.Map;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class UserDAO {

    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getString("status"));
        
        Timestamp createdTs = rs.getTimestamp("created_at");
        if (createdTs != null) {
            user.setCreatedAt(createdTs.toLocalDateTime());
        }
        
        return user;
    };

    public Integer createUser(User user) {
        logger.debug("Creating new user: {}", user.getEmail());
        
        String sql = "INSERT INTO users (name, email, password_hash, role, status) VALUES (?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getStatus() != null ? user.getStatus() : "ACTIVE");
            return ps;
        }, keyHolder);
        
        Map<String, Object> keys = keyHolder.getKeys();
        Integer userId;

        // Check if the keys map contains the 'user_id' column
        if (keys != null && keys.containsKey("user_id")) {
            userId = ((Number) keys.get("user_id")).intValue();
        } else if (keys != null && !keys.isEmpty()) {
            // As a fallback, try to get the first key if 'user_id' isn't explicitly named
            // This can happen with some JDBC driver configurations
            logger.warn("Could not find 'user_id' in generated keys, using first available key.");
            userId = ((Number) keys.values().iterator().next()).intValue();
        } else {
            // This is a serious problem if no keys are returned
            logger.error("Failed to retrieve generated key for new user.");
            throw new RuntimeException("Could not get generated user_id");
        }
        logger.info("User created successfully with ID: {}", userId);
        return userId;
    }

    public User findById(Integer userId) {
        logger.debug("Finding user by ID: {}", userId);
        String sql = "SELECT * FROM users WHERE user_id = ?";
        List<User> users = jdbcTemplate.query(sql, userRowMapper, userId);
        return users.isEmpty() ? null : users.get(0);
    }

    public User findByEmail(String email) {
        logger.debug("Finding user by email: {}", email);
        String sql = "SELECT * FROM users WHERE email = ?";
        List<User> users = jdbcTemplate.query(sql, userRowMapper, email);
        return users.isEmpty() ? null : users.get(0);
    }

    public List<User> findAll() {
        logger.debug("Finding all users");
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, userRowMapper);
    }

    public List<User> findByRole(String role) {
        logger.debug("Finding users by role: {}", role);
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY name";
        return jdbcTemplate.query(sql, userRowMapper, role);
    }

    public void updateUser(User user) {
        logger.debug("Updating user: {}", user.getUserId());
        String sql = "UPDATE users SET name = ?, email = ?, role = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE user_id = ?";
        jdbcTemplate.update(sql, user.getName(), user.getEmail(), user.getRole(), user.getStatus(), user.getUserId());
        logger.info("User updated successfully: {}", user.getUserId());
    }

    public void updatePassword(Integer userId, String passwordHash) {
        logger.debug("Updating password for user: {}", userId);
        String sql = "UPDATE users SET password_hash = ?, updated_at = CURRENT_TIMESTAMP WHERE user_id = ?";
        jdbcTemplate.update(sql, passwordHash, userId);
        logger.info("Password updated for user: {}", userId);
    }

    public void toggleUserStatus(Integer userId) {
        logger.debug("Toggling status for user: {}", userId);
        String sql = "UPDATE users SET status = CASE WHEN status = 'ACTIVE' THEN 'BLOCKED' ELSE 'ACTIVE' END, updated_at = CURRENT_TIMESTAMP WHERE user_id = ?";
        jdbcTemplate.update(sql, userId);
        logger.info("User status toggled: {}", userId);
    }

    public boolean emailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    public void deleteUser(Integer userId) {
        logger.debug("Deleting user: {}", userId);
        String sql = "DELETE FROM users WHERE user_id = ?";
        jdbcTemplate.update(sql, userId);
        logger.info("User deleted: {}", userId);
    }
}