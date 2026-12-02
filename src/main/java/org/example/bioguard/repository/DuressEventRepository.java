package org.example.bioguard.repository;

import org.example.bioguard.entity.DuressEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DuressEventRepository
        extends JpaRepository<DuressEvent, UUID> {

    List<DuressEvent> findByUserId(UUID userId);
}
