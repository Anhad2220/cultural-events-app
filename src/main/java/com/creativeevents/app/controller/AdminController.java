package com.creativeevents.app.controller;

import com.creativeevents.app.model.AuditLog;
import com.creativeevents.app.model.User;
import com.creativeevents.app.service.AuditService;
import com.creativeevents.app.service.EventService;
import com.creativeevents.app.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private EventService eventService;

    @Autowired
    private AuditService auditService;

    @GetMapping("/users")
    public String manageUsers(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isAdmin()) {
            return "redirect:/login";
        }

        logger.info("Admin {} accessing user management", user.getUserId());

        List<User> allUsers = userService.getAllUsers();
        
        long totalUsers = allUsers.size();
        long organizers = allUsers.stream().filter(User::isOrganizer).count();
        long attendees = allUsers.stream().filter(User::isAttendee).count();
        long activeUsers = allUsers.stream().filter(User::isActive).count();

        model.addAttribute("user", user);
        model.addAttribute("users", allUsers);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("organizers", organizers);
        model.addAttribute("attendees", attendees);
        model.addAttribute("activeUsers", activeUsers);

        return "admin/users";
    }

    @PostMapping("/users/{userId}/toggle-status")
    public String toggleUserStatus(@PathVariable Integer userId,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        
        User admin = (User) session.getAttribute("user");
        
        if (admin == null || !admin.isAdmin()) {
            return "redirect:/login";
        }

        logger.info("Admin {} toggling status for user {}", admin.getUserId(), userId);

        try {
            // Prevent admin from blocking themselves
            if (userId.equals(admin.getUserId())) {
                redirectAttributes.addFlashAttribute("error", "You cannot block yourself!");
                return "redirect:/admin/users";
            }

            userService.toggleUserStatus(userId, admin.getUserId());
            redirectAttributes.addFlashAttribute("success", "User status updated successfully!");
            
        } catch (Exception e) {
            logger.error("Failed to toggle user status: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to update user status");
        }

        return "redirect:/admin/users";
    }

    @GetMapping("/audit-logs")
    public String viewAuditLogs(@RequestParam(required = false) String action,
                               Model model,
                               HttpSession session) {
        
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isAdmin()) {
            return "redirect:/login";
        }

        logger.info("Admin {} viewing audit logs", user.getUserId());

        List<AuditLog> logs;
        
        if (action != null && !action.isEmpty()) {
            logs = auditService.getLogsByAction(action);
        } else {
            logs = auditService.getAllLogs();
        }

        model.addAttribute("user", user);
        model.addAttribute("logs", logs);
        model.addAttribute("selectedAction", action);

        return "admin/audit_log";
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isAdmin()) {
            return "redirect:/login";
        }

        logger.info("Admin {} accessing dashboard", user.getUserId());

        // Get statistics
        List<User> allUsers = userService.getAllUsers();
        int totalUsers = allUsers.size();
        int totalOrganizers = (int) allUsers.stream().filter(User::isOrganizer).count();
        int totalAttendees = (int) allUsers.stream().filter(User::isAttendee).count();
        int totalEvents = eventService.getAllEvents().size();
        int publishedEvents = (int) eventService.getAllEvents().stream()
                .filter(e -> "PUBLISHED".equals(e.getStatus()))
                .count();

        model.addAttribute("user", user);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalOrganizers", totalOrganizers);
        model.addAttribute("totalAttendees", totalAttendees);
        model.addAttribute("totalEvents", totalEvents);
        model.addAttribute("publishedEvents", publishedEvents);
        model.addAttribute("recentEvents", eventService.getAllEvents().stream().limit(5).toList());

        return "admin/dashboard";
    }

    @GetMapping("/events")
    public String manageEvents(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        
        if (user == null || !user.isAdmin()) {
            return "redirect:/login";
        }

        logger.info("Admin {} viewing all events", user.getUserId());

        model.addAttribute("user", user);
        model.addAttribute("events", eventService.getAllEvents());

        return "admin/events";
    }

    @PostMapping("/events/{eventId}/delete")
    public String deleteEvent(@PathVariable Integer eventId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        
        User admin = (User) session.getAttribute("user");
        
        if (admin == null || !admin.isAdmin()) {
            return "redirect:/login";
        }

        logger.info("Admin {} deleting event {}", admin.getUserId(), eventId);

        try {
            eventService.deleteEvent(eventId, admin.getUserId());
            redirectAttributes.addFlashAttribute("success", "Event deleted successfully!");
            
        } catch (Exception e) {
            logger.error("Failed to delete event: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to delete event");
        }

        return "redirect:/admin/events";
    }
}