
package org.example.bioguard.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginRateLimitService {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration BLOCK_DURATION = Duration.ofMinutes(15);

    private final ConcurrentHashMap<String, LoginAttempt> attempts =
            new ConcurrentHashMap<>();

    public boolean isBlocked(String clientIp) {
        LoginAttempt attempt = attempts.get(clientIp);

        if (attempt == null) {
            return false;
        }

        if (attempt.blockedUntil != null) {
            if (Instant.now().isBefore(attempt.blockedUntil)) {
                return true;
            }

            attempts.remove(clientIp, attempt);
        }

        return false;
    }

    public void recordFailedAttempt(String clientIp) {
        attempts.compute(clientIp, (ip, current) -> {

            Instant now = Instant.now();

            if (current == null ||
                    (current.blockedUntil != null &&
                            !now.isBefore(current.blockedUntil))) {
                current = new LoginAttempt();
            }

            current.failedAttempts++;

            if (current.failedAttempts >= MAX_ATTEMPTS) {
                current.blockedUntil = now.plus(BLOCK_DURATION);
            }

            return current;
        });
    }

    public void recordSuccessfulLogin(String clientIp) {
        attempts.remove(clientIp);
    }

    private static class LoginAttempt {
        private int failedAttempts = 0;
        private Instant blockedUntil = null;
    }
}

