
package org.example.bioguard.controller;

import org.example.bioguard.dto.DuressPinRequest;
import org.example.bioguard.entity.User;
import org.example.bioguard.repository.UserRepository;
import org.example.bioguard.service.DuressService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/duress")
public class DuressController {

    private final DuressService duressService;
    private final UserRepository userRepository;

    public DuressController(
            DuressService duressService,
            UserRepository userRepository
    ) {
        this.duressService = duressService;
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> registerDuressPin(
            Authentication authentication,
            @Valid @RequestBody DuressPinRequest request
    ) {

        User user = getAuthenticatedUser(authentication);

        duressService.registerDuressPin(
                user.getId(),
                request.pin()
        );

        return ResponseEntity.ok(Map.of(
                "message",
                "Duress PIN registered successfully."
        ));
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, String>> verifyDuressPin(
            Authentication authentication,
            @Valid @RequestBody DuressPinRequest request
    ) {

        User user = getAuthenticatedUser(authentication);

        duressService.verifyDuressPin(
                user.getId(),
                request.pin()
        );

        return ResponseEntity.ok(Map.of(
                "message",
                "Verification request received."
        ));
    }

    private User getAuthenticatedUser(
            Authentication authentication
    ) {

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Authenticated user not found."
                ));
    }
}
