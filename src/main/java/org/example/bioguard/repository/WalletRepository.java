
package org.example.bioguard.repository;

import org.example.bioguard.entity.Wallet;
import org.example.bioguard.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {

    Optional<Wallet> findByUser(User user);

    boolean existsByUser(User user);
}
