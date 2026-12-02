
package org.example.bioguard.controller;

import org.example.bioguard.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public Map<String, String> adminDashboard(
            Authentication authentication
    ) {
        return Map.of(
                "message", "Welcome to the BioGuard Admin Dashboard!",
                "authenticatedAdmin", authentication.getName(),
                "accessLevel", "ADMIN"
        );
    }

    @PutMapping("/users/reset-password")
    public ResponseEntity<Map<String, String>> resetUserPassword(
            @RequestBody Map<String, String> request
    ) {
        String email = request.get("email");
        String newPassword = request.get("newPassword");

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }

        userService.resetPassword(email, newPassword);

        return ResponseEntity.ok(Map.of(
                "message", "Password reset successfully.",
                "email", email
        ));
    }
}
