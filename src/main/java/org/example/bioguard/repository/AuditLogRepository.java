
package org.example.bioguard.repository;

import org.example.bioguard.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    List<AuditLog> findByActorEmailOrderByCreatedAtDesc(String actorEmail);

    List<AuditLog> findByActionOrderByCreatedAtDesc(String action);

    List<AuditLog> findByStatusOrderByCreatedAtDesc(String status);
}
