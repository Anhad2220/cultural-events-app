package com.creativeevents.app.controller;

import com.creativeevents.app.model.User;
import com.creativeevents.app.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public String home(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            if (user.isOrganizer()) {
                return "redirect:/events/my-events";
            } else if (user.isAdmin()) {
                return "redirect:/admin/users";
            }
        }
        return "redirect:/events/browse";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String email, 
                       @RequestParam String password,
                       HttpSession session, 
                       RedirectAttributes redirectAttributes) {
        
        logger.info("Login attempt for user: {}", email);
        
        try {
            User user = userService.authenticate(email, password);
            
            if (user == null) {
                redirectAttributes.addFlashAttribute("error", "Invalid email or password");
                return "redirect:/login";
            }
            
            session.setAttribute("user", user);
            logger.info("User logged in successfully: {}", email);
            
            if (user.isOrganizer()) {
                return "redirect:/events/my-events";
            } else if (user.isAdmin()) {
                return "redirect:/admin/users";
            } else {
                return "redirect:/events/browse";
            }
            
        } catch (Exception e) {
            logger.error("Login error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Login failed. Please try again.");
            return "redirect:/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            return "redirect:/";
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String name, 
                          @RequestParam String email,
                          @RequestParam String password, 
                          @RequestParam String role,
                          RedirectAttributes redirectAttributes) {
        
        logger.info("Registration attempt for: {}", email);
        
        try {
            userService.registerUser(name, email, password, role);
            redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
            logger.info("User registered successfully: {}", email);
            return "redirect:/login";
            
        } catch (Exception e) {
            logger.error("Registration error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            logger.info("User logged out: {}", user.getEmail());
        }
        session.invalidate();
        redirectAttributes.addFlashAttribute("success", "Logged out successfully");
        return "redirect:/login";
    }

    @GetMapping("/profile")
    public String profile(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        return "profile";
    }
}