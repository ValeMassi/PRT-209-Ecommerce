
package com.prt209.ecommerce.service;

import com.prt209.ecommerce.entity.AuditLog;
import com.prt209.ecommerce.repository.AuditLogRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public void log(String action, String entityName, String details, String status, String errorMessage)
    {
        try {
            AuditLog auditLog = new AuditLog();

            Authentication authentication =
                    SecurityContextHolder.getContext().getAuthentication();

            String username = authentication != null
                    && authentication.isAuthenticated()
                    ? authentication.getName()
                    : "SYSTEM";

            auditLog.setUsername(username);
            auditLog.setAction(action);
            auditLog.setEntityName(entityName);
            auditLog.setDetails(details);
            auditLog.setStatus(status);
            auditLog.setErrorMessage(errorMessage);

            auditLogRepository.save(auditLog);

        } catch (Exception exception) {
            // Audit failures must not interrupt the main business operation.
        }
    }

    public List<AuditLog> getAllLogs() {
        return auditLogRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<AuditLog> getLogsByEntity(String entityName) {
        return auditLogRepository
                .findByEntityNameOrderByCreatedAtDesc(entityName);
    }

    public List<AuditLog> getLogsByUsername(String username) {
        return auditLogRepository
                .findByUsernameOrderByCreatedAtDesc(username);
    }
}
