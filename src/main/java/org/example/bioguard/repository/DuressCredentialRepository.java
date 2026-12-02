
package org.example.bioguard.repository;

import org.example.bioguard.entity.DuressCredential;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface DuressCredentialRepository
        extends JpaRepository<DuressCredential, UUID> {

    Optional<DuressCredential> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);
}

