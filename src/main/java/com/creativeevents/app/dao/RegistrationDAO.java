package com.creativeevents.app.dao;

import com.creativeevents.app.model.Registration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map; // Make sure this import is here

@Repository
public class RegistrationDAO {

    private static final Logger logger = LoggerFactory.getLogger(RegistrationDAO.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Registration> registrationRowMapper = (rs, rowNum) -> {
        Registration reg = new Registration();
        reg.setRegistrationId(rs.getInt("registration_id"));
        reg.setUserId(rs.getInt("user_id"));
        reg.setEventId(rs.getInt("event_id"));
        reg.setTicketCode(rs.getString("ticket_code"));
        reg.setStatus(rs.getString("status"));
        
        Timestamp regDate = rs.getTimestamp("registration_date");
        if (regDate != null) {
            reg.setRegistrationDate(regDate.toLocalDateTime());
        }
        
        Timestamp checkedIn = rs.getTimestamp("checked_in_at");
        if (checkedIn != null) {
            reg.setCheckedInAt(checkedIn.toLocalDateTime());
        }
        
        try {
            reg.setUserName(rs.getString("user_name"));
            reg.setUserEmail(rs.getString("user_email"));
            reg.setEventTitle(rs.getString("event_title"));
            reg.setEventVenue(rs.getString("event_venue"));
            
            Timestamp eventStart = rs.getTimestamp("event_start_datetime");
            if (eventStart != null) {
                reg.setEventStartDatetime(eventStart.toLocalDateTime());
            }
        } catch (Exception e) {
            // Optional fields
        }
        
        return reg;
    };

    public Integer createRegistration(Registration registration) {
        logger.debug("Creating registration for user {} and event {}", registration.getUserId(), registration.getEventId());
        
        String sql = "INSERT INTO registrations (user_id, event_id, ticket_code, status) VALUES (?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, registration.getUserId());
            ps.setInt(2, registration.getEventId());
            ps.setString(3, registration.getTicketCode());
            ps.setString(4, registration.getStatus());
            return ps;
        }, keyHolder);
        
        // --- THIS IS THE FIX ---
        Map<String, Object> keys = keyHolder.getKeys();
        Integer registrationId = null;
        if (keys != null) {
            if (keys.containsKey("registration_id")) {
                registrationId = ((Number) keys.get("registration_id")).intValue();
            } else if (!keys.isEmpty()) {
                // Fallback for some drivers: get the first key
                registrationId = ((Number) keys.values().iterator().next()).intValue();
            }
        }

        if (registrationId != null) {
             logger.info("Registration created with ID: {}", registrationId);
             return registrationId;
        } else {
             logger.error("Could not retrieve generated key for registration.");
             throw new RuntimeException("Could not retrieve generated key for registration.");
        }
    }

    public Registration findById(Integer registrationId) {
        String sql = "SELECT r.*, u.name as user_name, u.email as user_email, " +
                     "e.title as event_title, e.venue as event_venue, e.start_datetime as event_start_datetime " +
                     "FROM registrations r " +
                     "JOIN users u ON r.user_id = u.user_id " +
                     "JOIN events e ON r.event_id = e.event_id " +
                     "WHERE r.registration_id = ?";
        
        List<Registration> registrations = jdbcTemplate.query(sql, registrationRowMapper, registrationId);
        return registrations.isEmpty() ? null : registrations.get(0);
    }

    public List<Registration> findByUserId(Integer userId) {
        logger.debug("Finding registrations for user: {}", userId);
        
        String sql = "SELECT r.*, u.name as user_name, u.email as user_email, " +
                     "e.title as event_title, e.venue as event_venue, e.start_datetime as event_start_datetime " +
                     "FROM registrations r " +
                     "JOIN users u ON r.user_id = u.user_id " +
                     "JOIN events e ON r.event_id = e.event_id " +
                     "WHERE r.user_id = ? " +
                     "ORDER BY r.registration_date DESC";
        
        return jdbcTemplate.query(sql, registrationRowMapper, userId);
    }

    public List<Registration> findByEventId(Integer eventId) {
        logger.debug("Finding registrations for event: {}", eventId);
        
        String sql = "SELECT r.*, u.name as user_name, u.email as user_email, " +
                     "e.title as event_title, e.venue as event_venue, e.start_datetime as event_start_datetime " +
                     "FROM registrations r " +
                     "JOIN users u ON r.user_id = u.user_id " +
                     "JOIN events e ON r.event_id = e.event_id " +
                     "WHERE r.event_id = ? " +
                     "ORDER BY r.registration_date DESC";
        
        return jdbcTemplate.query(sql, registrationRowMapper, eventId);
    }

    public Registration findByUserAndEvent(Integer userId, Integer eventId) {
        String sql = "SELECT * FROM registrations WHERE user_id = ? AND event_id = ?";
        List<Registration> registrations = jdbcTemplate.query(sql, registrationRowMapper, userId, eventId);
        return registrations.isEmpty() ? null : registrations.get(0);
    }

    public void updateStatus(Integer registrationId, String status) {
        logger.debug("Updating registration status: {} to {}", registrationId, status);
        String sql = "UPDATE registrations SET status = ? WHERE registration_id = ?";
        jdbcTemplate.update(sql, status, registrationId);
        logger.info("Registration status updated: {}", registrationId);
    }

    public void checkIn(Integer registrationId) {
        logger.debug("Checking in registration: {}", registrationId);
        String sql = "UPDATE registrations SET status = 'CHECKED_IN', checked_in_at = CURRENT_TIMESTAMP WHERE registration_id = ?";
        jdbcTemplate.update(sql, registrationId);
        logger.info("Registration checked in: {}", registrationId);
    }

    public Integer getEventRegistrationCount(Integer eventId) {
        String sql = "SELECT COUNT(*) FROM registrations WHERE event_id = ? AND status != 'CANCELLED'";
        return jdbcTemplate.queryForObject(sql, Integer.class, eventId);
    }

    public void cancelRegistration(Integer registrationId) {
        logger.debug("Cancelling registration: {}", registrationId);
        String sql = "UPDATE registrations SET status = 'CANCELLED' WHERE registration_id = ?";
        jdbcTemplate.update(sql, registrationId);
        logger.info("Registration cancelled: {}", registrationId);
    }
}
