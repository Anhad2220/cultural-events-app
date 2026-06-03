package com.creativeevents.app.service;

import com.creativeevents.app.dao.EventDAO;
import com.creativeevents.app.model.Event;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class EventService {

    private static final Logger logger = LoggerFactory.getLogger(EventService.class);
    private static final Logger auditLogger = LoggerFactory.getLogger("AUDIT_LOGGER");

    @Autowired
    private EventDAO eventDAO;

    @Autowired
    private AuditService auditService;

    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/";

    @Transactional
    public Integer createEvent(Event event, MultipartFile imageFile, Integer userId) {
        logger.info("Creating event: {} by user: {}", event.getTitle(), userId);
        
        try {
            // Handle image upload
            if (imageFile != null && !imageFile.isEmpty()) {
                String imagePath = saveImage(imageFile);
                event.setImagePath(imagePath);
            }
            
            // Set default status if not provided
            if (event.getStatus() == null || event.getStatus().isEmpty()) {
                event.setStatus("DRAFT");
            }
            
            // Validate dates
            if (event.getEndDatetime().isBefore(event.getStartDatetime())) {
                throw new IllegalArgumentException("End date must be after start date");
            }
            
            Integer eventId = eventDAO.createEvent(event);
            
            // Log audit
            auditService.logAction(userId, "CREATE", "events", eventId, 
                    "Created event: " + event.getTitle());
            
            logger.info("Event created successfully with ID: {}", eventId);
            return eventId;
            
        } catch (Exception e) {
            logger.error("Error creating event: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create event: " + e.getMessage());
        }
    }

    @Transactional
    public void updateEvent(Event event, MultipartFile imageFile, Integer userId) {
        logger.info("Updating event: {} by user: {}", event.getEventId(), userId);
        
        try {
            // Handle image upload if new image provided
            if (imageFile != null && !imageFile.isEmpty()) {
                String imagePath = saveImage(imageFile);
                event.setImagePath(imagePath);
            }
            
            // Validate dates
            if (event.getEndDatetime().isBefore(event.getStartDatetime())) {
                throw new IllegalArgumentException("End date must be after start date");
            }
            
            eventDAO.updateEvent(event);
            
            // Log audit
            auditService.logAction(userId, "UPDATE", "events", event.getEventId(), 
                    "Updated event: " + event.getTitle());
            
            logger.info("Event updated successfully: {}", event.getEventId());
            
        } catch (Exception e) {
            logger.error("Error updating event: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to update event: " + e.getMessage());
        }
    }

    @Transactional
    public void deleteEvent(Integer eventId, Integer userId) {
        logger.info("Deleting event: {} by user: {}", eventId, userId);
        
        try {
            Event event = eventDAO.findById(eventId);
            if (event == null) {
                throw new IllegalArgumentException("Event not found");
            }
            
            eventDAO.deleteEvent(eventId);
            
            // Log audit
            auditService.logAction(userId, "DELETE", "events", eventId, 
                    "Deleted event: " + event.getTitle());
            
            logger.info("Event deleted successfully: {}", eventId);
            
        } catch (Exception e) {
            logger.error("Error deleting event: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to delete event: " + e.getMessage());
        }
    }

    public Event getEventById(Integer eventId) {
        logger.debug("Fetching event by ID: {}", eventId);
        return eventDAO.findById(eventId);
    }

    public List<Event> getAllEvents() {
        logger.debug("Fetching all events");
        return eventDAO.findAll();
    }

    public List<Event> getPublishedEvents() {
        logger.debug("Fetching published events");
        return eventDAO.findPublishedEvents();
    }

    public List<Event> getEventsByOrganizer(Integer organizerId) {
        logger.debug("Fetching events for organizer: {}", organizerId);
        return eventDAO.findByOrganizerId(organizerId);
    }

    public List<Event> searchEvents(String keyword, String category, String status) {
        logger.debug("Searching events with filters");
        return eventDAO.searchEvents(keyword, category, status);
    }

    @Transactional
    public void publishEvent(Integer eventId, Integer userId) {
        logger.info("Publishing event: {} by user: {}", eventId, userId);
        
        try {
            Event event = eventDAO.findById(eventId);
            if (event == null) {
                throw new IllegalArgumentException("Event not found");
            }
            
            event.setStatus("PUBLISHED");
            eventDAO.updateEvent(event);
            
            // Log audit
            auditService.logAction(userId, "PUBLISH", "events", eventId, 
                    "Published event: " + event.getTitle());
            
            logger.info("Event published successfully: {}", eventId);
            
        } catch (Exception e) {
            logger.error("Error publishing event: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to publish event: " + e.getMessage());
        }
    }

    public boolean isEventFull(Integer eventId) {
        Event event = eventDAO.findById(eventId);
        if (event == null) {
            return true;
        }
        
        Integer registrationCount = eventDAO.getRegistrationCount(eventId);
        return registrationCount >= event.getCapacity();
    }

    private String saveImage(MultipartFile file) throws IOException {
        logger.debug("Saving image file: {}", file.getOriginalFilename());
        
        // Create upload directory if it doesn't exist
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String uniqueFilename = UUID.randomUUID().toString() + extension;
        
        // Save file
        Path filePath = Paths.get(UPLOAD_DIR + uniqueFilename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        logger.info("Image saved successfully: {}", uniqueFilename);
        return "/uploads/" + uniqueFilename;
    }

    public boolean canUserModifyEvent(Integer eventId, Integer userId, String userRole) {
        if ("ADMIN".equals(userRole)) {
            return true;
        }
        
        Event event = eventDAO.findById(eventId);
        return event != null && event.getOrganizerId().equals(userId);
    }
}