package com.creativeevents.app.service;

import com.creativeevents.app.dao.EventDAO;
import com.creativeevents.app.dao.RegistrationDAO;
import com.creativeevents.app.model.Event;
import com.creativeevents.app.model.Registration;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.StringWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class RegistrationService {

    private static final Logger logger = LoggerFactory.getLogger(RegistrationService.class);

    @Autowired
    private RegistrationDAO registrationDAO;

    @Autowired
    private EventDAO eventDAO;

    @Autowired
    private AuditService auditService;

    @Transactional
    public Integer registerForEvent(Integer userId, Integer eventId) {
        logger.info("Registering user {} for event {}", userId, eventId);
        
        // Check if event exists
        Event event = eventDAO.findById(eventId);
        if (event == null) {
            throw new IllegalArgumentException("Event not found");
        }
        
        // Check if event is published
        if (!"PUBLISHED".equals(event.getStatus())) {
            throw new IllegalArgumentException("Event is not available for registration");
        }
        
        // Check if already registered
        Registration existing = registrationDAO.findByUserAndEvent(userId, eventId);
        if (existing != null && !"CANCELLED".equals(existing.getStatus())) {
            throw new IllegalArgumentException("Already registered for this event");
        }
        
        // Check capacity
        Integer currentCount = registrationDAO.getEventRegistrationCount(eventId);
        if (currentCount >= event.getCapacity()) {
            throw new IllegalArgumentException("Event is full");
        }
        
        // Generate unique ticket code
        String ticketCode = generateTicketCode(eventId);
        
        Registration registration = new Registration();
        registration.setUserId(userId);
        registration.setEventId(eventId);
        registration.setTicketCode(ticketCode);
        registration.setStatus("CONFIRMED");
        
        Integer registrationId = registrationDAO.createRegistration(registration);
        
        auditService.logAction(userId, "REGISTER", "registrations", registrationId, 
                "Registered for event: " + event.getTitle());
        
        logger.info("Registration successful: {}", registrationId);
        return registrationId;
    }

    public List<Registration> getUserRegistrations(Integer userId) {
        logger.debug("Fetching registrations for user: {}", userId);
        return registrationDAO.findByUserId(userId);
    }

    public List<Registration> getEventAttendees(Integer eventId) {
        logger.debug("Fetching attendees for event: {}", eventId);
        return registrationDAO.findByEventId(eventId);
    }

    public Registration getRegistrationById(Integer registrationId) {
        return registrationDAO.findById(registrationId);
    }

    @Transactional
    public void checkInAttendee(Integer registrationId, Integer organizerId) {
        logger.info("Checking in attendee: {}", registrationId);
        
        Registration registration = registrationDAO.findById(registrationId);
        if (registration == null) {
            throw new IllegalArgumentException("Registration not found");
        }
        
        if ("CHECKED_IN".equals(registration.getStatus())) {
            throw new IllegalArgumentException("Already checked in");
        }
        
        if ("CANCELLED".equals(registration.getStatus())) {
            throw new IllegalArgumentException("Registration is cancelled");
        }
        
        registrationDAO.checkIn(registrationId);
        
        auditService.logAction(organizerId, "CHECK_IN", "registrations", registrationId, 
                "Checked in attendee: " + registration.getUserName());
        
        logger.info("Attendee checked in: {}", registrationId);
    }

    @Transactional
    public void cancelRegistration(Integer registrationId, Integer userId) {
        logger.info("Cancelling registration: {}", registrationId);
        
        Registration registration = registrationDAO.findById(registrationId);
        if (registration == null) {
            throw new IllegalArgumentException("Registration not found");
        }
        
        if (!registration.getUserId().equals(userId)) {
            throw new IllegalArgumentException("Unauthorized to cancel this registration");
        }
        
        if ("CANCELLED".equals(registration.getStatus())) {
            throw new IllegalArgumentException("Registration already cancelled");
        }
        
        registrationDAO.cancelRegistration(registrationId);
        
        auditService.logAction(userId, "CANCEL", "registrations", registrationId, 
                "Cancelled registration for event: " + registration.getEventTitle());
        
        logger.info("Registration cancelled: {}", registrationId);
    }

    public String exportAttendeesToCSV(Integer eventId) throws IOException {
        logger.info("Exporting attendees for event: {}", eventId);
        
        List<Registration> attendees = registrationDAO.findByEventId(eventId);
        
        StringWriter writer = new StringWriter();
        CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT
                .withHeader("Ticket Code", "Name", "Email", "Status", "Registration Date", "Checked In"));
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        
        for (Registration reg : attendees) {
            csvPrinter.printRecord(
                    reg.getTicketCode(),
                    reg.getUserName(),
                    reg.getUserEmail(),
                    reg.getStatus(),
                    reg.getRegistrationDate() != null ? reg.getRegistrationDate().format(formatter) : "",
                    reg.getCheckedInAt() != null ? reg.getCheckedInAt().format(formatter) : ""
            );
        }
        
        csvPrinter.flush();
        logger.info("CSV export completed for event: {}", eventId);
        return writer.toString();
    }

    private String generateTicketCode(Integer eventId) {
        String uuid = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        return String.format("TKT-%d-%s", eventId, uuid.substring(0, 10));
    }

    public boolean hasUserRegistered(Integer userId, Integer eventId) {
        Registration registration = registrationDAO.findByUserAndEvent(userId, eventId);
        return registration != null && !"CANCELLED".equals(registration.getStatus());
    }

    public boolean canRegister(Integer eventId) {
        Event event = eventDAO.findById(eventId);
        if (event == null || !"PUBLISHED".equals(event.getStatus())) {
            return false;
        }
        
        Integer currentCount = registrationDAO.getEventRegistrationCount(eventId);
        return currentCount < event.getCapacity();
    }
}