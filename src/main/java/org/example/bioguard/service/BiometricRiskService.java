
package org.example.bioguard.service;

import org.springframework.stereotype.Service;

@Service
public class BiometricRiskService {

    public enum RiskLevel {
        LOW,
        ELEVATED,
        HIGH,
        CRITICAL
    }

    public RiskLevel assessRisk(
            boolean fingerprintVerified,
            int heartRateBpm
    ) {

        if (heartRateBpm < 30 || heartRateBpm > 220) {
            throw new IllegalArgumentException(
                    "Heart rate must be between 30 and 220 BPM."
            );
        }

        boolean abnormalHeartRate =
                heartRateBpm < 50 || heartRateBpm > 120;

        if (!fingerprintVerified && abnormalHeartRate) {
            return RiskLevel.CRITICAL;
        }

        if (!fingerprintVerified) {
            return RiskLevel.HIGH;
        }

        if (abnormalHeartRate) {
            return RiskLevel.ELEVATED;
        }

        return RiskLevel.LOW;
    }

    public String getRiskDescription(RiskLevel riskLevel) {

        return switch (riskLevel) {
            case LOW ->
                    "Biometric readings appear within expected prototype limits.";

            case ELEVATED ->
                    "Unusual heart rate detected. Additional verification recommended.";

            case HIGH ->
                    "Fingerprint verification failed. Transaction requires further verification.";

            case CRITICAL ->
                    "Fingerprint verification failed and heart rate is abnormal. Transaction should be flagged for urgent review.";
        };
    }
}

