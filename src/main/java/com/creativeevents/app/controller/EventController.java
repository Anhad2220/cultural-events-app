package com.creativeevents.app.controller;

import com.creativeevents.app.model.Event;
import com.creativeevents.app.model.User;
import com.creativeevents.app.service.EventService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/events")
public class EventController {

    private static final Logger logger = LoggerFactory.getLogger(EventController.class);

    @Autowired
    private EventService eventService;

    // List all published events (for attendees and guests)
    @GetMapping("/browse")
    public String browseEvents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            Model model,
            HttpSession session) {
        
        logger.info("Browsing published events");
        
        List<Event> events;
        if (keyword != null || category != null) {
            events = eventService.searchEvents(keyword, category, "PUBLISHED");
        } else {
            events = eventService.getPublishedEvents();
        }
        
        model.addAttribute("events", events);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("user", session.getAttribute("user"));
        
        return "event_list";
    }

    // View event details
    @GetMapping("/{id}")
    public String viewEvent(@PathVariable Integer id, Model model, HttpSession session) {
        logger.info("Viewing event details: {}", id);
        
        Event event = eventService.getEventById(id);
        if (event == null) {
            return "redirect:/events/browse?error=Event not found";
        }
        
        model.addAttribute("event", event);
        model.addAttribute("user", session.getAttribute("user"));
        
        return "event_detail";
    }

    // Organizer: List my events
    @GetMapping("/my-events")
    public String myEvents(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isOrganizer()) {
            return "redirect:/login";
        }
        
        logger.info("Viewing events for organizer: {}", user.getUserId());
        
        List<Event> events = eventService.getEventsByOrganizer(user.getUserId());
        model.addAttribute("events", events);
        model.addAttribute("user", user);
        
        return "organizer-dashboard";
    }

    // Show create event form
    @GetMapping("/create")
    public String showCreateForm(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isOrganizer()) {
            return "redirect:/login";
        }
        
        model.addAttribute("event", new Event());
        model.addAttribute("user", user);
        model.addAttribute("isEdit", false);
        
        return "event_form";
    }

    // Create new event
    @PostMapping("/create")
    public String createEvent(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String category,
            @RequestParam String venue,
            @RequestParam String address,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDatetime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDatetime,
            @RequestParam Integer capacity,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) MultipartFile imageFile,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isOrganizer()) {
            return "redirect:/login";
        }
        
        try {
            Event event = new Event();
            event.setTitle(title);
            event.setDescription(description);
            event.setCategory(category);
            event.setVenue(venue);
            event.setAddress(address);
            event.setStartDatetime(startDatetime);
            event.setEndDatetime(endDatetime);
            event.setCapacity(capacity);
            event.setStatus(status != null ? status : "DRAFT");
            event.setOrganizerId(user.getUserId());
            
            Integer eventId = eventService.createEvent(event, imageFile, user.getUserId());
            
            logger.info("Event created successfully: {}", eventId);
            redirectAttributes.addFlashAttribute("success", "Event created successfully!");
            
            return "redirect:/events/my-events";
            
        } catch (Exception e) {
            logger.error("Error creating event: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to create event: " + e.getMessage());
            return "redirect:/events/create";
        }
    }

    // Show edit event form
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Integer id, Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isOrganizer()) {
            return "redirect:/login";
        }
        
        Event event = eventService.getEventById(id);
        
        if (event == null) {
            return "redirect:/events/my-events?error=Event not found";
        }
        
        if (!eventService.canUserModifyEvent(id, user.getUserId(), user.getRole())) {
            return "redirect:/events/my-events?error=Unauthorized";
        }
        
        model.addAttribute("event", event);
        model.addAttribute("user", user);
        model.addAttribute("isEdit", true);
        
        return "event_form";
    }

    // Update event
    @PostMapping("/{id}/edit")
    public String updateEvent(
            @PathVariable Integer id,
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam String category,
            @RequestParam String venue,
            @RequestParam String address,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDatetime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDatetime,
            @RequestParam Integer capacity,
            @RequestParam String status,
            @RequestParam(required = false) MultipartFile imageFile,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isOrganizer()) {
            return "redirect:/login";
        }
        
        if (!eventService.canUserModifyEvent(id, user.getUserId(), user.getRole())) {
            redirectAttributes.addFlashAttribute("error", "Unauthorized to edit this event");
            return "redirect:/events/my-events";
        }
        
        try {
            Event event = eventService.getEventById(id);
            event.setTitle(title);
            event.setDescription(description);
            event.setCategory(category);
            event.setVenue(venue);
            event.setAddress(address);
            event.setStartDatetime(startDatetime);
            event.setEndDatetime(endDatetime);
            event.setCapacity(capacity);
            event.setStatus(status);
            
            eventService.updateEvent(event, imageFile, user.getUserId());
            
            logger.info("Event updated successfully: {}", id);
            redirectAttributes.addFlashAttribute("success", "Event updated successfully!");
            
            return "redirect:/events/my-events";
            
        } catch (Exception e) {
            logger.error("Error updating event: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to update event: " + e.getMessage());
            return "redirect:/events/" + id + "/edit";
        }
    }

    // Delete event
    @PostMapping("/{id}/delete")
    public String deleteEvent(
            @PathVariable Integer id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isOrganizer()) {
            return "redirect:/login";
        }
        
        if (!eventService.canUserModifyEvent(id, user.getUserId(), user.getRole())) {
            redirectAttributes.addFlashAttribute("error", "Unauthorized to delete this event");
            return "redirect:/events/my-events";
        }
        
        try {
            eventService.deleteEvent(id, user.getUserId());
            logger.info("Event deleted successfully: {}", id);
            redirectAttributes.addFlashAttribute("success", "Event deleted successfully!");
            
        } catch (Exception e) {
            logger.error("Error deleting event: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to delete event: " + e.getMessage());
        }
        
        return "redirect:/events/my-events";
    }

    // Publish event
    @PostMapping("/{id}/publish")
    public String publishEvent(
            @PathVariable Integer id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isOrganizer()) {
            return "redirect:/login";
        }
        
        try {
            eventService.publishEvent(id, user.getUserId());
            redirectAttributes.addFlashAttribute("success", "Event published successfully!");
            
        } catch (Exception e) {
            logger.error("Error publishing event: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to publish event: " + e.getMessage());
        }
        
        return "redirect:/events/my-events";
    }
}