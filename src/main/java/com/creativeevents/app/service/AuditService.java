// AuditService.java
package com.creativeevents.app.service;

import com.creativeevents.app.dao.AuditLogDAO;
import com.creativeevents.app.model.AuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {

    private static final Logger logger = LoggerFactory.getLogger(AuditService.class);
    private static final Logger auditLogger = LoggerFactory.getLogger("AUDIT_LOGGER");

    @Autowired
    private AuditLogDAO auditLogDAO;

    public void logAction(Integer userId, String action, String targetTable, Integer targetId, String message) {
        logAction(userId, action, targetTable, targetId, message, null);
    }

    public void logAction(Integer userId, String action, String targetTable, Integer targetId, String message, String ipAddress) {
        try {
            // Log to database
            auditLogDAO.createLog(userId, action, targetTable, targetId, message, ipAddress);
            
            // Log to file
            auditLogger.info("User ID: {}, Action: {}, Table: {}, ID: {}, Message: {}", 
                    userId, action, targetTable, targetId, message);
            
            logger.debug("Audit log created for action: {}", action);
        } catch (Exception e) {
            logger.error("Failed to create audit log: {}", e.getMessage(), e);
        }
    }

    public List<AuditLog> getAllLogs() {
        return auditLogDAO.findAll();
    }

    public List<AuditLog> getLogsByUser(Integer userId) {
        return auditLogDAO.findByUserId(userId);
    }

    public List<AuditLog> getLogsByAction(String action) {
        return auditLogDAO.findByAction(action);
    }
}

