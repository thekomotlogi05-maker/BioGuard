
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

import java.util.ArrayList;
import java.util.LinkedHashMap;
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

        List<Map<String, Object>> response = new ArrayList<>();

        for (WalletTransaction transaction : transactions) {

            Map<String, Object> item = new LinkedHashMap<>();

            item.put("transactionId", transaction.getId());
            item.put("type", transaction.getType());
            item.put("direction", transaction.getDirection());
            item.put("status", transaction.getStatus());
            item.put("amount", transaction.getAmount());
            item.put("currency", transaction.getCurrency());
            item.put("createdAt", transaction.getCreatedAt());

            response.add(item);
        }

        return ResponseEntity.ok(response);
    }
}
