
package org.example.bioguard.service;

import org.example.bioguard.entity.BiometricRecord;
import org.example.bioguard.repository.BiometricRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BiometricService {

    private final BiometricRecordRepository biometricRecordRepository;
    private final BiometricRiskService biometricRiskService;

    public BiometricService(
            BiometricRecordRepository biometricRecordRepository,
            BiometricRiskService biometricRiskService
    ) {
        this.biometricRecordRepository = biometricRecordRepository;
        this.biometricRiskService = biometricRiskService;
    }

    @Transactional
    public BiometricRecord recordBiometrics(
            UUID userId,
            boolean fingerprintVerified,
            int heartRateBpm
    ) {

        BiometricRiskService.RiskLevel riskLevel =
                biometricRiskService.assessRisk(
                        fingerprintVerified,
                        heartRateBpm
                );

        BiometricRecord record = new BiometricRecord(
                userId,
                fingerprintVerified,
                heartRateBpm,
                riskLevel.name()
        );

        return biometricRecordRepository.save(record);
    }

    @Transactional(readOnly = true)
    public List<BiometricRecord> getBiometricHistory(UUID userId) {
        return biometricRecordRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public BiometricRecord getLatestBiometricRecord(UUID userId) {

        return biometricRecordRepository
                .findFirstByUserIdOrderByRecordedAtDesc(userId)
                .orElseThrow(() -> new IllegalStateException(
                        "No biometric assessment found. Please verify your biometrics first."
                ));
    }

    @Transactional(readOnly = true)
    public void verifyBiometricForTransaction(UUID userId) {

        BiometricRecord record = getLatestBiometricRecord(userId);

        LocalDateTime expiryTime = record.getRecordedAt().plusMinutes(5);

        if (LocalDateTime.now().isAfter(expiryTime)) {
            throw new IllegalStateException(
                    "Biometric assessment has expired. Please verify your biometrics again."
            );
        }

        if (!"LOW".equals(record.getRiskLevel())) {
            throw new IllegalStateException(
                    "Transaction blocked. Biometric risk level: "
                            + record.getRiskLevel()
            );
        }
    }
}
