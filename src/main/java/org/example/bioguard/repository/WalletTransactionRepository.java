
package org.example.bioguard.repository;

import org.example.bioguard.entity.Wallet;
import org.example.bioguard.entity.WalletTransaction;
import org.example.bioguard.entity.TransactionType;
import org.example.bioguard.entity.TransactionStatus;
import org.example.bioguard.entity.TransactionDirection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface WalletTransactionRepository
        extends JpaRepository<WalletTransaction, UUID> {

    List<WalletTransaction> findByWalletOrderByCreatedAtDesc(Wallet wallet);

    List<WalletTransaction> findByWalletAndTypeOrderByCreatedAtDesc(
            Wallet wallet,
            TransactionType type
    );

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM WalletTransaction t
            WHERE t.wallet = :wallet
            AND t.type = :type
            AND t.status = :status
            AND t.direction = :direction
            AND t.createdAt >= :startOfDay
            AND t.createdAt < :startOfNextDay
            """)
    BigDecimal getCompletedTransactionTotal(
            @Param("wallet") Wallet wallet,
            @Param("type") TransactionType type,
            @Param("status") TransactionStatus status,
            @Param("direction") TransactionDirection direction,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("startOfNextDay") LocalDateTime startOfNextDay
    );
}
