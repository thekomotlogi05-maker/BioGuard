
package org.example.bioguard.repository;

import org.example.bioguard.entity.BiometricRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BiometricRecordRepository
        extends JpaRepository<BiometricRecord, UUID> {

    List<BiometricRecord> findByUserId(UUID userId);

    Optional<BiometricRecord> findFirstByUserIdOrderByRecordedAtDesc(
            UUID userId
    );
}
