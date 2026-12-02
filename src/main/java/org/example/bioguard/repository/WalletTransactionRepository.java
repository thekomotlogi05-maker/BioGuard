
package org.example.bioguard.repository;

import org.example.bioguard.entity.Wallet;
import org.example.bioguard.entity.WalletTransaction;
import org.example.bioguard.entity.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface WalletTransactionRepository
        extends JpaRepository<WalletTransaction, UUID> {

    List<WalletTransaction> findByWalletOrderByCreatedAtDesc(
            Wallet wallet
    );

    List<WalletTransaction> findByWalletAndTypeOrderByCreatedAtDesc(
            Wallet wallet,
            TransactionType type
    );
}
