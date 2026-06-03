package com.creativeevents.app.controller;

import com.creativeevents.app.model.Registration;
import com.creativeevents.app.model.User;
import com.creativeevents.app.service.EventService;
import com.creativeevents.app.service.RegistrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/registrations")
public class RegistrationController {

    private static final Logger logger = LoggerFactory.getLogger(RegistrationController.class);

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private EventService eventService;

    @PostMapping("/register")
    public String registerForEvent(@RequestParam Integer eventId, 
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Please login to register for events");
            return "redirect:/login";
        }

        logger.info("User {} attempting to register for event {}", user.getUserId(), eventId);

        try {
            Integer registrationId = registrationService.registerForEvent(user.getUserId(), eventId);
            redirectAttributes.addFlashAttribute("success", "Successfully registered for event! Your ticket code has been generated.");
            logger.info("Registration successful: {}", registrationId);
            return "redirect:/events/" + eventId;
            
        } catch (Exception e) {
            logger.error("Registration failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/events/" + eventId;
        }
    }

    @GetMapping("/my-registrations")
    public String myRegistrations(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            return "redirect:/login";
        }

        logger.debug("Fetching registrations for user: {}", user.getUserId());

        List<Registration> registrations = registrationService.getUserRegistrations(user.getUserId());
        model.addAttribute("registrations", registrations);
        model.addAttribute("user", user);
        
        return "my_registrations";
    }

    @GetMapping("/event/{eventId}/attendees")
    public String eventAttendees(@PathVariable Integer eventId, 
                                 Model model, 
                                 HttpSession session) {
        
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isOrganizer()) {
            return "redirect:/login";
        }

        logger.debug("Organizer {} viewing attendees for event {}", user.getUserId(), eventId);

        // Verify organizer owns this event
        if (!eventService.canUserModifyEvent(eventId, user.getUserId(), user.getRole())) {
            return "redirect:/events/my-events?error=Unauthorized";
        }

        List<Registration> attendees = registrationService.getEventAttendees(eventId);
        model.addAttribute("attendees", attendees);
        model.addAttribute("eventId", eventId);
        model.addAttribute("event", eventService.getEventById(eventId));
        model.addAttribute("user", user);
        
        return "attendee_list";
    }

    @PostMapping("/{id}/checkin")
    public String checkIn(@PathVariable Integer id, 
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isOrganizer()) {
            return "redirect:/login";
        }

        logger.info("Checking in registration: {}", id);

        try {
            Registration reg = registrationService.getRegistrationById(id);
            registrationService.checkInAttendee(id, user.getUserId());
            redirectAttributes.addFlashAttribute("success", "Attendee checked in successfully!");
            return "redirect:/registrations/event/" + reg.getEventId() + "/attendees";
            
        } catch (Exception e) {
            logger.error("Check-in failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/events/my-events";
        }
    }

    @PostMapping("/{id}/cancel")
    public String cancelRegistration(@PathVariable Integer id,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            return "redirect:/login";
        }

        logger.info("Cancelling registration: {}", id);

        try {
            registrationService.cancelRegistration(id, user.getUserId());
            redirectAttributes.addFlashAttribute("success", "Registration cancelled successfully!");
            
        } catch (Exception e) {
            logger.error("Cancellation failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/registrations/my-registrations";
    }

    @GetMapping("/event/{eventId}/export-csv")
    public ResponseEntity<String> exportCSV(@PathVariable Integer eventId, 
                                           HttpSession session) {
        
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isOrganizer()) {
            return ResponseEntity.status(401).body("Unauthorized");
        }

        logger.info("Exporting CSV for event: {}", eventId);

        try {
            String csv = registrationService.exportAttendeesToCSV(eventId);
            
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=attendees-event-" + eventId + ".csv")
                    .contentType(MediaType.parseMediaType("text/csv"))
                    .body(csv);
                    
        } catch (Exception e) {
            logger.error("CSV export failed: {}", e.getMessage());
            return ResponseEntity.status(500).body("Error exporting CSV: " + e.getMessage());
        }
    }
}