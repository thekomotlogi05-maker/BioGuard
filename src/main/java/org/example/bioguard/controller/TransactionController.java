
package org.example.bioguard.controller;

import org.example.bioguard.entity.User;
import org.example.bioguard.entity.Wallet;
import org.example.bioguard.entity.WalletTransaction;
import org.example.bioguard.repository.UserRepository;
import org.example.bioguard.repository.WalletRepository;
import org.example.bioguard.repository.WalletTransactionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;

    public TransactionController(
            UserRepository userRepository,
            WalletRepository walletRepository,
            WalletTransactionRepository transactionRepository
    ) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<List<Map<String, Object>>> getMyTransactions(
            Authentication authentication
    ) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found.")
                );

        Wallet wallet = walletRepository.findByUser(user)
                .orElseThrow(() ->
                        new IllegalArgumentException("Wallet not found.")
                );

        List<WalletTransaction> transactions =
                transactionRepository.findByWalletOrderByCreatedAtDesc(wallet);

        List<Map<String, Object>> response = transactions.stream()
                .map(transaction -> Map.<String, Object>of(
                        "transactionId", transaction.getId(),
                        "type", transaction.getType(),
                        "status", transaction.getStatus(),
                        "amount", transaction.getAmount(),
                        "currency", transaction.getCurrency(),
                        "createdAt", transaction.getCreatedAt()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }
}
