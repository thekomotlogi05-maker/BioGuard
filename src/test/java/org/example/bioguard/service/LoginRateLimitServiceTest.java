
package org.example.bioguard.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginRateLimitServiceTest {

    private LoginRateLimitService rateLimitService;

    @BeforeEach
    void setUp() {
        rateLimitService = new LoginRateLimitService();
    }

    @Test
    void newClientIsNotBlocked() {
        assertFalse(rateLimitService.isBlocked("192.168.1.10"));
    }

    @Test
    void clientIsBlockedAfterFiveFailedAttempts() {
        String clientIp = "192.168.1.10";

        for (int i = 0; i < 5; i++) {
            rateLimitService.recordFailedAttempt(clientIp);
        }

        assertTrue(rateLimitService.isBlocked(clientIp));
    }

    @Test
    void clientIsNotBlockedAfterFewerThanFiveFailedAttempts() {
        String clientIp = "192.168.1.10";

        for (int i = 0; i < 4; i++) {
            rateLimitService.recordFailedAttempt(clientIp);
        }

        assertFalse(rateLimitService.isBlocked(clientIp));
    }

    @Test
    void successfulLoginResetsFailedAttempts() {
        String clientIp = "192.168.1.10";

        for (int i = 0; i < 4; i++) {
            rateLimitService.recordFailedAttempt(clientIp);
        }

        rateLimitService.recordSuccessfulLogin(clientIp);

        assertFalse(rateLimitService.isBlocked(clientIp));

        for (int i = 0; i < 4; i++) {
            rateLimitService.recordFailedAttempt(clientIp);
        }

        assertFalse(rateLimitService.isBlocked(clientIp));
    }

    @Test
    void differentClientsHaveIndependentAttemptLimits() {
        String firstClient = "192.168.1.10";
        String secondClient = "192.168.1.20";

        for (int i = 0; i < 5; i++) {
            rateLimitService.recordFailedAttempt(firstClient);
        }

        assertTrue(rateLimitService.isBlocked(firstClient));
        assertFalse(rateLimitService.isBlocked(secondClient));
    }
}

