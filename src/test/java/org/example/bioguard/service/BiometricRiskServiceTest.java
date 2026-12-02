
package org.example.bioguard.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BiometricRiskServiceTest {

    private final BiometricRiskService biometricRiskService =
            new BiometricRiskService();

    @Test
    void assessRiskReturnsLowWhenFingerprintVerifiedAndHeartRateNormal() {

        BiometricRiskService.RiskLevel result =
                biometricRiskService.assessRisk(true, 80);

        assertEquals(BiometricRiskService.RiskLevel.LOW, result);
    }

    @Test
    void assessRiskReturnsElevatedWhenHeartRateIsAbnormal() {

        BiometricRiskService.RiskLevel result =
                biometricRiskService.assessRisk(true, 135);

        assertEquals(BiometricRiskService.RiskLevel.ELEVATED, result);
    }

    @Test
    void assessRiskReturnsHighWhenFingerprintVerificationFails() {

        BiometricRiskService.RiskLevel result =
                biometricRiskService.assessRisk(false, 80);

        assertEquals(BiometricRiskService.RiskLevel.HIGH, result);
    }

    @Test
    void assessRiskReturnsCriticalWhenFingerprintFailsAndHeartRateIsAbnormal() {

        BiometricRiskService.RiskLevel result =
                biometricRiskService.assessRisk(false, 135);

        assertEquals(BiometricRiskService.RiskLevel.CRITICAL, result);
    }

    @Test
    void assessRiskAcceptsMinimumValidHeartRate() {

        BiometricRiskService.RiskLevel result =
                biometricRiskService.assessRisk(true, 30);

        assertEquals(BiometricRiskService.RiskLevel.ELEVATED, result);
    }

    @Test
    void assessRiskAcceptsMaximumValidHeartRate() {

        BiometricRiskService.RiskLevel result =
                biometricRiskService.assessRisk(true, 220);

        assertEquals(BiometricRiskService.RiskLevel.ELEVATED, result);
    }

    @Test
    void assessRiskRejectsHeartRateBelowMinimum() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> biometricRiskService.assessRisk(true, 29)
                );

        assertEquals(
                "Heart rate must be between 30 and 220 BPM.",
                exception.getMessage()
        );
    }

    @Test
    void assessRiskRejectsHeartRateAboveMaximum() {

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> biometricRiskService.assessRisk(true, 221)
                );

        assertEquals(
                "Heart rate must be between 30 and 220 BPM.",
                exception.getMessage()
        );
    }

    @Test
    void getRiskDescriptionReturnsCorrectDescriptionForEveryRiskLevel() {

        assertEquals(
                "Biometric readings appear within expected prototype limits.",
                biometricRiskService.getRiskDescription(
                        BiometricRiskService.RiskLevel.LOW
                )
        );

        assertEquals(
                "Unusual heart rate detected. Additional verification recommended.",
                biometricRiskService.getRiskDescription(
                        BiometricRiskService.RiskLevel.ELEVATED
                )
        );

        assertEquals(
                "Fingerprint verification failed. Transaction requires further verification.",
                biometricRiskService.getRiskDescription(
                        BiometricRiskService.RiskLevel.HIGH
                )
        );

        assertEquals(
                "Fingerprint verification failed and heart rate is abnormal. Transaction should be flagged for urgent review.",
                biometricRiskService.getRiskDescription(
                        BiometricRiskService.RiskLevel.CRITICAL
                )
        );
    }
}

