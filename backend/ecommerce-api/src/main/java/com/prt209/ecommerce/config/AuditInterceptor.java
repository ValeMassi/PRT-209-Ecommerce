
package com.prt209.ecommerce.config;

import com.prt209.ecommerce.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuditInterceptor implements HandlerInterceptor {

    private final AuditService auditService;

    public AuditInterceptor(AuditService auditService) {
        this.auditService = auditService;
    }

    @Override
    public void afterCompletion(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception exception) {

        String uri = request.getRequestURI();

        if (uri.startsWith("/api/audit")) {
            return;
        }

        String[] segments = uri.split("/");
        String entityName = segments.length > 2
                ? segments[2]
                : "UNKNOWN";

        String action = request.getMethod();
        String status = response.getStatus() >= 400
                || exception != null
                ? "ERROR"
                : "SUCCESS";

        String errorMessage = exception != null
                ? exception.getMessage()
                : response.getStatus() >= 400
                    ? "HTTP " + response.getStatus()
                    : null;

        String details = action + " " + uri
                + " | HTTP " + response.getStatus();

        auditService.log(
                action,
                entityName,
                details,
                status,
                errorMessage
        );
    }
}
