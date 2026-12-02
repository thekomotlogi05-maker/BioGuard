
package org.example.bioguard.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "biometric_records")
public class BiometricRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private boolean fingerprintVerified;

    @Column(nullable = false)
    private int heartRateBpm;

    @Column(name = "risk_level")
    private String riskLevel;

    @Column(nullable = false)
    private LocalDateTime recordedAt;

    public BiometricRecord() {
    }

    public BiometricRecord(
            UUID userId,
            boolean fingerprintVerified,
            int heartRateBpm
    ) {
        this(
                userId,
                fingerprintVerified,
                heartRateBpm,
                "UNASSESSED"
        );
    }

    public BiometricRecord(
            UUID userId,
            boolean fingerprintVerified,
            int heartRateBpm,
            String riskLevel
    ) {
        this.userId = userId;
        this.fingerprintVerified = fingerprintVerified;
        this.heartRateBpm = heartRateBpm;
        this.riskLevel = riskLevel;
        this.recordedAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (recordedAt == null) {
            recordedAt = LocalDateTime.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public boolean isFingerprintVerified() {
        return fingerprintVerified;
    }

    public void setFingerprintVerified(boolean fingerprintVerified) {
        this.fingerprintVerified = fingerprintVerified;
    }

    public int getHeartRateBpm() {
        return heartRateBpm;
    }

    public void setHeartRateBpm(int heartRateBpm) {
        this.heartRateBpm = heartRateBpm;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}
