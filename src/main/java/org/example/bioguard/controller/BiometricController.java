
package org.example.bioguard.controller;

import org.example.bioguard.entity.BiometricRecord;
import org.example.bioguard.entity.User;
import org.example.bioguard.repository.UserRepository;
import org.example.bioguard.service.BiometricService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/biometrics")
public class BiometricController {

    private final BiometricService biometricService;
    private final UserRepository userRepository;

    public BiometricController(
            BiometricService biometricService,
            UserRepository userRepository
    ) {
        this.biometricService = biometricService;
        this.userRepository = userRepository;
    }

    @PostMapping("/record")
    public ResponseEntity<BiometricRecord> recordBiometrics(
            Authentication authentication,
            @RequestParam boolean fingerprintVerified,
            @RequestParam int heartRateBpm
    ) {
        User user = getAuthenticatedUser(authentication);

        BiometricRecord record = biometricService.recordBiometrics(
                user.getId(),
                fingerprintVerified,
                heartRateBpm
        );

        return ResponseEntity.ok(record);
    }

    @GetMapping("/history")
    public ResponseEntity<List<BiometricRecord>> getBiometricHistory(
            Authentication authentication
    ) {
        User user = getAuthenticatedUser(authentication);

        return ResponseEntity.ok(
                biometricService.getBiometricHistory(user.getId())
        );
    }

    private User getAuthenticatedUser(Authentication authentication) {

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found."
                ));
    }
}
