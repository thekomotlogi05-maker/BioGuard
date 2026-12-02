
package org.example.bioguard.service;

import org.example.bioguard.entity.DuressCredential;
import org.example.bioguard.entity.User;
import org.example.bioguard.repository.DuressCredentialRepository;
import org.example.bioguard.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DuressService {

    private final DuressCredentialRepository duressCredentialRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DuressEventService duressEventService;
    private final AuditLogService auditLogService;

    public DuressService(
            DuressCredentialRepository duressCredentialRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            DuressEventService duressEventService,
            AuditLogService auditLogService
    ) {
        this.duressCredentialRepository = duressCredentialRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.duressEventService = duressEventService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public void registerDuressPin(UUID userId, String pin) {

        validatePin(pin);

        if (duressCredentialRepository.existsByUserId(userId)) {
            throw new IllegalStateException(
                    "A duress PIN has already been registered."
            );
        }

        DuressCredential credential = new DuressCredential(
                userId,
                passwordEncoder.encode(pin)
        );

        duressCredentialRepository.save(credential);
    }

    @Transactional
    public boolean verifyDuressPin(UUID userId, String pin) {

        if (pin == null || !pin.matches("\\d{6}")) {
            return false;
        }

        boolean matches = duressCredentialRepository.findByUserId(userId)
                .map(credential ->
                        passwordEncoder.matches(
                                pin,
                                credential.getPinHash()
                        )
                )
                .orElse(false);

        if (matches) {

            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "User not found."
                    ));

            user.setAccountLocked(true);
            userRepository.save(user);

            duressEventService.recordDuressEvent(userId);

            auditLogService.logEvent(
                    user.getEmail(),
                    "DURESS_PIN_TRIGGERED",
                    "USER",
                    user.getId().toString(),
                    "Duress PIN verified. Account locked and security incident flagged for review.",
                    "FLAGGED_FOR_REVIEW"
            );
        }

        return matches;
    }

    private void validatePin(String pin) {

        if (pin == null || !pin.matches("\\d{6}")) {
            throw new IllegalArgumentException(
                    "Duress PIN must contain exactly 6 digits."
            );
        }
    }
}
