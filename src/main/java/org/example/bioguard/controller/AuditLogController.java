
package org.example.bioguard.controller;

import org.example.bioguard.entity.AuditLog;
import org.example.bioguard.service.AuditLogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public ResponseEntity<List<AuditLog>> getAllAuditLogs() {
        return ResponseEntity.ok(
                auditLogService.getAllAuditLogs()
        );
    }

    @GetMapping("/actor/{email}")
    public ResponseEntity<List<AuditLog>> getAuditLogsByActor(
            @PathVariable String email
    ) {
        return ResponseEntity.ok(
                auditLogService.getAuditLogsByActor(email)
        );
    }

    @GetMapping("/action/{action}")
    public ResponseEntity<List<AuditLog>> getAuditLogsByAction(
            @PathVariable String action
    ) {
        return ResponseEntity.ok(
                auditLogService.getAuditLogsByAction(action)
        );
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<AuditLog>> getAuditLogsByStatus(
            @PathVariable String status
    ) {
        return ResponseEntity.ok(
                auditLogService.getAuditLogsByStatus(status)
        );
    }
}

