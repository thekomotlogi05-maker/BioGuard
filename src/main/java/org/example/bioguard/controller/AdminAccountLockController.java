
package org.example.bioguard.controller;

import org.example.bioguard.entity.User;
import org.example.bioguard.repository.UserRepository;
import org.example.bioguard.service.AuditLogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminAccountLockController {

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public AdminAccountLockController(
            UserRepository userRepository,
            AuditLogService auditLogService
    ) {
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllUsers() {

        List<Map<String, Object>> users = userRepository.findAll()
                .stream()
                .map(user -> Map.<String, Object>of(
                        "id", user.getId(),
                        "firstName", user.getFirstName(),
                        "lastName", user.getLastName(),
                        "email", user.getEmail(),
                        "role", user.getRole(),
                        "accountLocked", user.isAccountLocked()
                ))
                .toList();

        return ResponseEntity.ok(users);
    }

    @PutMapping("/{userId}/unlock")
    @Transactional
    public ResponseEntity<Map<String, String>> unlockAccount(
            @PathVariable UUID userId,
            Authentication authentication
    ) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found."
                ));

        user.setAccountLocked(false);
        userRepository.save(user);

        auditLogService.logEvent(
                authentication.getName(),
                "ACCOUNT_UNLOCKED",
                "USER",
                user.getId().toString(),
                "Administrator unlocked account for " + user.getEmail(),
                "SUCCESS"
        );

        return ResponseEntity.ok(Map.of(
                "message", "Account unlocked successfully.",
                "email", user.getEmail()
        ));
    }
}
