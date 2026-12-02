
package org.example.bioguard.controller;

import org.example.bioguard.entity.User;
import org.example.bioguard.entity.Role;
import org.example.bioguard.repository.UserRepository;
import org.example.bioguard.service.AuditLogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminAccountLockControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private Authentication authentication;

    @Mock
    private User user;

    private AdminAccountLockController controller;

    private UUID userId;

    @BeforeEach
    void setUp() {
        controller = new AdminAccountLockController(
                userRepository,
                auditLogService
        );

        userId = UUID.randomUUID();
    }

    @Test
    void getAllUsersSuccessfully() {

        when(userRepository.findAll()).thenReturn(List.of(user));

        when(user.getId()).thenReturn(userId);
        when(user.getFirstName()).thenReturn("John");
        when(user.getLastName()).thenReturn("Doe");
        when(user.getEmail()).thenReturn("john@example.com");
        when(user.getRole()).thenReturn(Role.USER);
        when(user.isAccountLocked()).thenReturn(false);

        ResponseEntity<List<Map<String, Object>>> response =
                controller.getAllUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());

        Map<String, Object> returnedUser = response.getBody().get(0);

        assertEquals(userId, returnedUser.get("id"));
        assertEquals("John", returnedUser.get("firstName"));
        assertEquals("Doe", returnedUser.get("lastName"));
        assertEquals("john@example.com", returnedUser.get("email"));
        assertEquals(Role.USER, returnedUser.get("role"));
        assertEquals(false, returnedUser.get("accountLocked"));

        verify(userRepository).findAll();
    }

    @Test
    void getAllUsersReturnsEmptyListWhenNoUsersExist() {

        when(userRepository.findAll()).thenReturn(List.of());

        ResponseEntity<List<Map<String, Object>>> response =
                controller.getAllUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isEmpty());

        verify(userRepository).findAll();
    }

    @Test
    void unlockAccountSuccessfully() {

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(userId);
        when(user.getEmail()).thenReturn("test@example.com");

        when(authentication.getName())
                .thenReturn("admin@bioguard.com");

        ResponseEntity<Map<String, String>> response =
                controller.unlockAccount(userId, authentication);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals(
                "Account unlocked successfully.",
                response.getBody().get("message")
        );

        assertEquals(
                "test@example.com",
                response.getBody().get("email")
        );

        verify(user).setAccountLocked(false);
        verify(userRepository).save(user);
    }

    @Test
    void unlockAccountRecordsAdministratorInAuditLog() {

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(user.getId()).thenReturn(userId);
        when(user.getEmail()).thenReturn("test@example.com");

        when(authentication.getName())
                .thenReturn("admin@bioguard.com");

        controller.unlockAccount(userId, authentication);

        verify(auditLogService).logEvent(
                "admin@bioguard.com",
                "ACCOUNT_UNLOCKED",
                "USER",
                userId.toString(),
                "Administrator unlocked account for test@example.com",
                "SUCCESS"
        );
    }

    @Test
    void unlockAccountReturnsNotFoundWhenUserDoesNotExist() {

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.unlockAccount(userId, authentication)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("User not found.", exception.getReason());

        verify(userRepository, never()).save(any());
        verifyNoInteractions(auditLogService);
    }

    @Test
    void unlockAccountDoesNotSaveOrAuditWhenUserDoesNotExist() {

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> controller.unlockAccount(userId, authentication)
        );

        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any());

        verifyNoInteractions(auditLogService);
    }
}
