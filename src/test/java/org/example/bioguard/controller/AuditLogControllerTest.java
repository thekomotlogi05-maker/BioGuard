
package org.example.bioguard.controller;

import org.example.bioguard.entity.AuditLog;
import org.example.bioguard.service.AuditLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuditLogControllerTest {

    @Mock
    private AuditLogService auditLogService;

    private AuditLogController controller;

    @BeforeEach
    void setUp() {
        controller = new AuditLogController(auditLogService);
    }

    @Test
    void getAllAuditLogsSuccessfully() {

        List<AuditLog> auditLogs = List.of(
                mock(AuditLog.class),
                mock(AuditLog.class)
        );

        when(auditLogService.getAllAuditLogs())
                .thenReturn(auditLogs);

        ResponseEntity<List<AuditLog>> response =
                controller.getAllAuditLogs();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(auditLogs, response.getBody());

        verify(auditLogService).getAllAuditLogs();
    }

    @Test
    void getAuditLogsByActorSuccessfully() {

        String email = "admin@bioguard.com";

        List<AuditLog> auditLogs = List.of(
                mock(AuditLog.class)
        );

        when(auditLogService.getAuditLogsByActor(email))
                .thenReturn(auditLogs);

        ResponseEntity<List<AuditLog>> response =
                controller.getAuditLogsByActor(email);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(auditLogs, response.getBody());

        verify(auditLogService).getAuditLogsByActor(email);
    }

    @Test
    void getAuditLogsByActionSuccessfully() {

        String action = "ACCOUNT_UNLOCKED";

        List<AuditLog> auditLogs = List.of(
                mock(AuditLog.class)
        );

        when(auditLogService.getAuditLogsByAction(action))
                .thenReturn(auditLogs);

        ResponseEntity<List<AuditLog>> response =
                controller.getAuditLogsByAction(action);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(auditLogs, response.getBody());

        verify(auditLogService).getAuditLogsByAction(action);
    }

    @Test
    void getAuditLogsByStatusSuccessfully() {

        String status = "SUCCESS";

        List<AuditLog> auditLogs = List.of(
                mock(AuditLog.class)
        );

        when(auditLogService.getAuditLogsByStatus(status))
                .thenReturn(auditLogs);

        ResponseEntity<List<AuditLog>> response =
                controller.getAuditLogsByStatus(status);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(auditLogs, response.getBody());

        verify(auditLogService).getAuditLogsByStatus(status);
    }
}

