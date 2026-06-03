package com.creativeevents.app.util;

import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.security.SecureRandom;
import java.util.regex.Pattern;

public class PasswordUtil {

    private static final Logger logger = LoggerFactory.getLogger(PasswordUtil.class);
    
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_PASSWORD_LENGTH = 100;
    private static final int BCRYPT_ROUNDS = 10;
    
    // Password strength patterns
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]");

    /**
     * Hash a password using BCrypt
     * @param plainPassword plain text password
     * @return hashed password
     */
    public static String hashPassword(String plainPassword) {
        logger.debug("Hashing password");
        
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        
        validatePassword(plainPassword);
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(BCRYPT_ROUNDS));
    }

    /**
     * Verify a password against a hash
     * @param plainPassword plain text password to verify
     * @param hashedPassword hashed password to compare against
     * @return true if password matches, false otherwise
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (Exception e) {
            logger.error("Error verifying password", e);
            return false;
        }
    }

    /**
     * Validate password meets minimum requirements
     * @param password password to validate
     * @throws IllegalArgumentException if password is invalid
     */
    public static void validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                "Password must be at least " + MIN_PASSWORD_LENGTH + " characters long"
            );
        }
        
        if (password.length() > MAX_PASSWORD_LENGTH) {
            throw new IllegalArgumentException(
                "Password must not exceed " + MAX_PASSWORD_LENGTH + " characters"
            );
        }
        
        // Check for common weak passwords
        if (isCommonPassword(password)) {
            throw new IllegalArgumentException("Password is too common. Please choose a stronger password");
        }
    }

    /**
     * Check password strength
     * @param password password to check
     * @return strength score (0-4)
     */
    public static int getPasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return 0;
        }
        
        int strength = 0;
        
        // Length check
        if (password.length() >= 8) strength++;
        if (password.length() >= 12) strength++;
        
        // Character variety checks
        if (UPPERCASE_PATTERN.matcher(password).find()) strength++;
        if (LOWERCASE_PATTERN.matcher(password).find()) strength++;
        if (DIGIT_PATTERN.matcher(password).find()) strength++;
        if (SPECIAL_CHAR_PATTERN.matcher(password).find()) strength++;
        
        // Normalize to 0-4 scale
        return Math.min(4, strength / 2);
    }

    /**
     * Get password strength description
     * @param password password to evaluate
     * @return strength description
     */
    public static String getPasswordStrengthDescription(String password) {
        int strength = getPasswordStrength(password);
        
        switch (strength) {
            case 0:
            case 1:
                return "Weak";
            case 2:
                return "Fair";
            case 3:
                return "Good";
            case 4:
                return "Strong";
            default:
                return "Unknown";
        }
    }

    /**
     * Check if password is commonly used
     * @param password password to check
     * @return true if password is common, false otherwise
     */
    private static boolean isCommonPassword(String password) {
        String[] commonPasswords = {
            "password", "123456", "12345678", "qwerty", "abc123", 
            "monkey", "1234567", "letmein", "trustno1", "dragon",
            "baseball", "iloveyou", "master", "sunshine", "ashley",
            "bailey", "passw0rd", "shadow", "123123", "654321",
            "superman", "qazwsx", "michael", "football"
        };
        
        String lowerPassword = password.toLowerCase();
        for (String common : commonPasswords) {
            if (lowerPassword.equals(common)) {
                return true;
            }
        }
        
        return false;
    }

    /**
     * Generate a random password
     * @param length desired length of password
     * @return randomly generated password
     */
    public static String generateRandomPassword(int length) {
        if (length < MIN_PASSWORD_LENGTH) {
            length = MIN_PASSWORD_LENGTH;
        }
        
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder(length);
        
        for (int i = 0; i < length; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        return password.toString();
    }

    /**
     * Check if password needs to be rehashed (e.g., algorithm updated)
     * @param hashedPassword existing hashed password
     * @return true if password should be rehashed
     */
    public static boolean needsRehash(String hashedPassword) {
        if (hashedPassword == null || !hashedPassword.startsWith("$2a$")) {
            return true;
        }
        
        try {
            // Extract the cost factor from the hash
            String[] parts = hashedPassword.split("\\$");
            if (parts.length >= 3) {
                int cost = Integer.parseInt(parts[2]);
                return cost < BCRYPT_ROUNDS;
            }
        } catch (Exception e) {
            logger.warn("Error parsing password hash", e);
        }
        
        return false;
    }
}