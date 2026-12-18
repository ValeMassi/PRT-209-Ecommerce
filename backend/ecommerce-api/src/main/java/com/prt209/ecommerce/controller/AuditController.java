
package com.prt209.ecommerce.controller;

import com.prt209.ecommerce.entity.AuditLog;
import com.prt209.ecommerce.service.AuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@PreAuthorize("hasRole('ADMIN')")
public class AuditController {

    private final AuditService auditService;

    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    @GetMapping
    public ResponseEntity<List<AuditLog>> getAllLogs() {
        return ResponseEntity.ok(auditService.getAllLogs());
    }

    @GetMapping("/entity/{entityName}")
    public ResponseEntity<List<AuditLog>> getLogsByEntity(
            @PathVariable String entityName) {

        return ResponseEntity.ok(
                auditService.getLogsByEntity(entityName)
        );
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<List<AuditLog>> getLogsByUsername(
            @PathVariable String username) {

        return ResponseEntity.ok(
                auditService.getLogsByUsername(username)
        );
    }
}
