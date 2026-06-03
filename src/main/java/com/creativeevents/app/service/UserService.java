package com.creativeevents.app.service;

import com.creativeevents.app.dao.UserDAO;
import com.creativeevents.app.model.User;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    @Autowired
    private UserDAO userDAO;

    @Autowired
    private AuditService auditService;

    @Transactional
    public Integer registerUser(String name, String email, String password, String role) {
        logger.info("Registering new user: {}", email);
        
        if (userDAO.emailExists(email)) {
            throw new IllegalArgumentException("Email already registered");
        }
        
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
        
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        user.setRole(role);
        user.setStatus("ACTIVE");
        
        Integer userId = userDAO.createUser(user);
        
        auditService.logAction(userId, "REGISTER", "users", userId, "User registered: " + email);
        
        logger.info("User registered successfully: {}", userId);
        return userId;
    }

    public User authenticate(String email, String password) {
        logger.debug("Authenticating user: {}", email);
        
        User user = userDAO.findByEmail(email);
        
        if (user == null) {
            logger.warn("Authentication failed: User not found - {}", email);
            return null;
        }
        
        if (!"ACTIVE".equals(user.getStatus())) {
            logger.warn("Authentication failed: User blocked - {}", email);
            return null;
        }
        
        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            logger.warn("Authentication failed: Invalid password - {}", email);
            return null;
        }
        
        auditService.logAction(user.getUserId(), "LOGIN", "users", user.getUserId(), "User logged in: " + email);
        
        logger.info("User authenticated successfully: {}", email);
        return user;
    }

    public User getUserById(Integer userId) {
        return userDAO.findById(userId);
    }

    public User getUserByEmail(String email) {
        return userDAO.findByEmail(email);
    }

    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    public List<User> getUsersByRole(String role) {
        return userDAO.findByRole(role);
    }

    @Transactional
    public void updateUser(User user, Integer adminUserId) {
        logger.info("Updating user: {}", user.getUserId());
        userDAO.updateUser(user);
        auditService.logAction(adminUserId, "UPDATE", "users", user.getUserId(), "User updated: " + user.getEmail());
    }

    @Transactional
    public void toggleUserStatus(Integer userId, Integer adminUserId) {
        logger.info("Toggling status for user: {}", userId);
        User user = userDAO.findById(userId);
        userDAO.toggleUserStatus(userId);
        auditService.logAction(adminUserId, "TOGGLE_STATUS", "users", userId, "User status toggled: " + user.getEmail());
    }

    @Transactional
    public void changePassword(Integer userId, String oldPassword, String newPassword) {
        logger.info("Changing password for user: {}", userId);
        
        User user = userDAO.findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found");
        }
        
        if (!BCrypt.checkpw(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        
        if (newPassword.length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters");
        }
        
        String newPasswordHash = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        userDAO.updatePassword(userId, newPasswordHash);
        
        auditService.logAction(userId, "CHANGE_PASSWORD", "users", userId, "Password changed");
        logger.info("Password changed successfully for user: {}", userId);
    }

    public boolean isEmailAvailable(String email) {
        return !userDAO.emailExists(email);
    }
}