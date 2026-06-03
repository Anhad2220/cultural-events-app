package com.creativeevents.app.controller;

import com.creativeevents.app.model.Event;
import com.creativeevents.app.model.User;
import com.creativeevents.app.service.EventService;
import com.creativeevents.app.service.RegistrationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private static final Logger logger = LoggerFactory.getLogger(DashboardController.class);

    @Autowired
    private EventService eventService;

    @Autowired
    private RegistrationService registrationService;

    @GetMapping("/organizer")
    public String organizerDashboard(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isOrganizer()) {
            return "redirect:/login";
        }

        logger.info("Loading organizer dashboard for user: {}", user.getUserId());

        List<Event> myEvents = eventService.getEventsByOrganizer(user.getUserId());
        
        // Calculate statistics
        int totalEvents = myEvents.size();
        int publishedEvents = (int) myEvents.stream()
                .filter(Event::isPublished)
                .count();
        int draftEvents = (int) myEvents.stream()
                .filter(Event::isDraft)
                .count();
        
        int totalAttendees = 0;
        for (Event event : myEvents) {
            totalAttendees += (event.getRegistrationCount() != null ? event.getRegistrationCount() : 0);
        }

        // Find top events by registration
        List<Event> topEvents = myEvents.stream()
                .sorted((e1, e2) -> {
                    int count1 = e1.getRegistrationCount() != null ? e1.getRegistrationCount() : 0;
                    int count2 = e2.getRegistrationCount() != null ? e2.getRegistrationCount() : 0;
                    return Integer.compare(count2, count1);
                })
                .limit(5)
                .toList();

        model.addAttribute("user", user);
        model.addAttribute("totalEvents", totalEvents);
        model.addAttribute("publishedEvents", publishedEvents);
        model.addAttribute("draftEvents", draftEvents);
        model.addAttribute("totalAttendees", totalAttendees);
        model.addAttribute("events", myEvents);
        model.addAttribute("topEvents", topEvents);

        return "organizer-dashboard";
    }

    @GetMapping("/attendee")
    public String attendeeDashboard(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            return "redirect:/login";
        }

        logger.info("Loading attendee dashboard for user: {}", user.getUserId());

        model.addAttribute("user", user);
        model.addAttribute("registrations", registrationService.getUserRegistrations(user.getUserId()));
        model.addAttribute("upcomingEvents", eventService.getPublishedEvents());

        return "dashboard";
    }

    @GetMapping("/reports")
    public String reports(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isOrganizer()) {
            return "redirect:/login";
        }

        logger.info("Loading reports for organizer: {}", user.getUserId());

        List<Event> myEvents = eventService.getEventsByOrganizer(user.getUserId());
        
        // Generate category-wise statistics
        Map<String, Integer> categoryStats = new HashMap<>();
        Map<String, Integer> categoryAttendees = new HashMap<>();
        
        for (Event event : myEvents) {
            String category = event.getCategory();
            categoryStats.put(category, categoryStats.getOrDefault(category, 0) + 1);
            
            int attendees = event.getRegistrationCount() != null ? event.getRegistrationCount() : 0;
            categoryAttendees.put(category, categoryAttendees.getOrDefault(category, 0) + attendees);
        }

        model.addAttribute("user", user);
        model.addAttribute("events", myEvents);
        model.addAttribute("categoryStats", categoryStats);
        model.addAttribute("categoryAttendees", categoryAttendees);

        return "reports";
    }
}