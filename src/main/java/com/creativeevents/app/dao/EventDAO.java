package com.creativeevents.app.dao;

import com.creativeevents.app.model.Event;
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
public class EventDAO {

    private static final Logger logger = LoggerFactory.getLogger(EventDAO.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<Event> eventRowMapper = (rs, rowNum) -> {
        Event event = new Event();
        event.setEventId(rs.getInt("event_id"));
        event.setTitle(rs.getString("title"));
        event.setDescription(rs.getString("description"));
        event.setCategory(rs.getString("category"));
        event.setVenue(rs.getString("venue"));
        event.setAddress(rs.getString("address"));
        
        Timestamp startTs = rs.getTimestamp("start_datetime");
        if (startTs != null) {
            event.setStartDatetime(startTs.toLocalDateTime());
        }
        
        Timestamp endTs = rs.getTimestamp("end_datetime");
        if (endTs != null) {
            event.setEndDatetime(endTs.toLocalDateTime());
        }
        
        event.setCapacity(rs.getInt("capacity"));
        event.setStatus(rs.getString("status"));
        event.setImagePath(rs.getString("image_path"));
        event.setOrganizerId(rs.getInt("organizer_id"));
        
        Timestamp createdTs = rs.getTimestamp("created_at");
        if (createdTs != null) {
            event.setCreatedAt(createdTs.toLocalDateTime());
        }
        
        // Optional fields
        try {
            event.setOrganizerName(rs.getString("organizer_name"));
        } catch (Exception e) {
            // Column not in query
        }
        
        try {
            event.setRegistrationCount(rs.getInt("registration_count"));
            event.setAvailableSeats(rs.getInt("available_seats"));
        } catch (Exception e) {
            // Columns not in query
        }
        
        return event;
    };

    public Integer createEvent(Event event) {
        logger.debug("Creating new event: {}", event.getTitle());
        
        String sql = "INSERT INTO events (title, description, category, venue, address, " +
                     "start_datetime, end_datetime, capacity, status, image_path, organizer_id) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, event.getTitle());
            ps.setString(2, event.getDescription());
            ps.setString(3, event.getCategory());
            ps.setString(4, event.getVenue());
            ps.setString(5, event.getAddress());
            ps.setTimestamp(6, Timestamp.valueOf(event.getStartDatetime()));
            ps.setTimestamp(7, Timestamp.valueOf(event.getEndDatetime()));
            ps.setInt(8, event.getCapacity());
            ps.setString(9, event.getStatus() != null ? event.getStatus() : "DRAFT");
            ps.setString(10, event.getImagePath());
            ps.setInt(11, event.getOrganizerId());
            return ps;
        }, keyHolder);
        
        // --- THIS IS THE FIX ---
        // We get the specific key from the map, not just keyHolder.getKey()
        Map<String, Object> keys = keyHolder.getKeys();
        Integer eventId = null;
        if (keys != null) {
            if (keys.containsKey("event_id")) {
                eventId = ((Number) keys.get("event_id")).intValue();
            } else if (!keys.isEmpty()) {
                // Fallback for some drivers: get the first key
                eventId = ((Number) keys.values().iterator().next()).intValue();
            }
        }

        if (eventId != null) {
             logger.info("Event created successfully with ID: {}", eventId);
             return eventId;
        } else {
             logger.error("Could not retrieve generated key for event: {}", event.getTitle());
             throw new RuntimeException("Could not retrieve generated key for event.");
        }
    }

    // === THIS IS THE NEW, CORRECTED METHOD ===
    public Event findById(Integer eventId) {
        logger.debug("Finding event by ID: {}", eventId);
        
        String sql = "SELECT e.*, u.name as organizer_name, " +
                     "COUNT(r.registration_id) as registration_count, " +
                     "(e.capacity - COUNT(r.registration_id)) as available_seats " +
                     "FROM events e " +
                     "LEFT JOIN users u ON e.organizer_id = u.user_id " +
                     "LEFT JOIN registrations r ON e.event_id = r.event_id AND r.status != 'CANCELLED' " +
                     "WHERE e.event_id = ? " +
                     "GROUP BY e.event_id, u.name";
        
        List<Event> events = jdbcTemplate.query(sql, eventRowMapper, eventId);
        return events.isEmpty() ? null : events.get(0);
    }
    // === END OF CORRECTED METHOD ===

    public List<Event> findAll() {
        logger.debug("Finding all events");
        
        String sql = "SELECT e.*, u.name as organizer_name, " +
                     "COUNT(r.registration_id) as registration_count, " +
                     "(e.capacity - COUNT(r.registration_id)) as available_seats " +
                     "FROM events e " +
                     "LEFT JOIN users u ON e.organizer_id = u.user_id " +
                     "LEFT JOIN registrations r ON e.event_id = r.event_id AND r.status != 'CANCELLED' " +
                     "GROUP BY e.event_id, u.name " +
                     "ORDER BY e.created_at DESC";
        
        return jdbcTemplate.query(sql, eventRowMapper);
    }

    public List<Event> findPublishedEvents() {
        logger.debug("Finding published events");
        
        String sql = "SELECT e.*, u.name as organizer_name, " +
                     "COUNT(r.registration_id) as registration_count, " +
                     "(e.capacity - COUNT(r.registration_id)) as available_seats " +
                     "FROM events e " +
                     "LEFT JOIN users u ON e.organizer_id = u.user_id " +
                     "LEFT JOIN registrations r ON e.event_id = r.event_id AND r.status != 'CANCELLED' " +
                     "WHERE e.status = 'PUBLISHED' " +
                     "GROUP BY e.event_id, u.name " +
                     "ORDER BY e.start_datetime ASC";
        
        return jdbcTemplate.query(sql, eventRowMapper);
    }

    public List<Event> findByOrganizerId(Integer organizerId) {
        logger.debug("Finding events for organizer: {}", organizerId);
        
        String sql = "SELECT e.*, u.name as organizer_name, " +
                     "COUNT(r.registration_id) as registration_count, " +
                     "(e.capacity - COUNT(r.registration_id)) as available_seats " +
                     "FROM events e " +
                     "LEFT JOIN users u ON e.organizer_id = u.user_id " +
                     "LEFT JOIN registrations r ON e.event_id = r.event_id AND r.status != 'CANCELLED' " +
                     "WHERE e.organizer_id = ? " +
                     "GROUP BY e.event_id, u.name " +
                     "ORDER BY e.created_at DESC";
        
        return jdbcTemplate.query(sql, eventRowMapper, organizerId);
    }

    public List<Event> searchEvents(String keyword, String category, String status) {
        logger.debug("Searching events with keyword: {}, category: {}, status: {}", keyword, category, status);
        
        StringBuilder sql = new StringBuilder(
                "SELECT e.*, u.name as organizer_name, " +
                "COUNT(r.registration_id) as registration_count, " +
                "(e.capacity - COUNT(r.registration_id)) as available_seats " +
                "FROM events e " +
                "LEFT JOIN users u ON e.organizer_id = u.user_id " +
                "LEFT JOIN registrations r ON e.event_id = r.event_id AND r.status != 'CANCELLED' " +
                "WHERE 1=1 ");
        
        if (keyword != null && !keyword.isEmpty()) {
            sql.append("AND (LOWER(e.title) LIKE LOWER(?) OR LOWER(e.description) LIKE LOWER(?)) ");
        }
        
        if (category != null && !category.isEmpty()) {
            sql.append("AND e.category = ? ");
        }
        
        if (status != null && !status.isEmpty()) {
            sql.append("AND e.status = ? ");
        }
        
        sql.append("GROUP BY e.event_id, u.name ORDER BY e.start_datetime ASC");
        
        return jdbcTemplate.query(sql.toString(), ps -> {
            int paramIndex = 1;
            if (keyword != null && !keyword.isEmpty()) {
                String searchPattern = "%" + keyword + "%";
                ps.setString(paramIndex++, searchPattern);
                ps.setString(paramIndex++, searchPattern);
            }
            if (category != null && !category.isEmpty()) {
                ps.setString(paramIndex++, category);
            }
            if (status != null && !status.isEmpty()) {
                ps.setString(paramIndex++, status);
            }
        }, eventRowMapper);
    }

    public void updateEvent(Event event) {
        logger.debug("Updating event: {}", event.getEventId());
        
        String sql = "UPDATE events SET title = ?, description = ?, category = ?, venue = ?, " +
                     "address = ?, start_datetime = ?, end_datetime = ?, capacity = ?, " +
                     "status = ?, image_path = ?, updated_at = CURRENT_TIMESTAMP " +
                     "WHERE event_id = ?";
        
        jdbcTemplate.update(sql,
                event.getTitle(),
                event.getDescription(),
                event.getCategory(),
                event.getVenue(),
                event.getAddress(),
                Timestamp.valueOf(event.getStartDatetime()),
                Timestamp.valueOf(event.getEndDatetime()),
                event.getCapacity(),
                event.getStatus(),
                event.getImagePath(),
                event.getEventId());
        
        logger.info("Event updated successfully: {}", event.getEventId());
    }

    public void deleteEvent(Integer eventId) {
        logger.debug("Deleting event: {}", eventId);
        
        String sql = "DELETE FROM events WHERE event_id = ?";
        jdbcTemplate.update(sql, eventId);
        
        logger.info("Event deleted successfully: {}", eventId);
    }

    public Integer getRegistrationCount(Integer eventId) {
        String sql = "SELECT COUNT(*) FROM registrations WHERE event_id = ? AND status != 'CANCELLED'";
        return jdbcTemplate.queryForObject(sql, Integer.class, eventId);
    }
}

