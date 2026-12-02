
package org.example.bioguard.controller;

import org.example.bioguard.dto.DepositRequest;
import org.example.bioguard.dto.TransferRequest;
import org.example.bioguard.dto.WithdrawalRequest;
import org.example.bioguard.entity.Wallet;
import org.example.bioguard.entity.WalletTransaction;
import org.example.bioguard.entity.TransactionType;
import org.example.bioguard.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createWallet(
            Authentication authentication
    ) {
        Wallet wallet = walletService.createWallet(authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "message", "Wallet created successfully.",
                "walletId", wallet.getId(),
                "balance", wallet.getBalance(),
                "currency", wallet.getCurrency()
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getMyWallet(
            Authentication authentication
    ) {
        Wallet wallet = walletService.getWallet(authentication.getName());

        return ResponseEntity.ok(Map.of(
                "walletId", wallet.getId(),
                "balance", wallet.getBalance(),
                "currency", wallet.getCurrency(),
                "createdAt", wallet.getCreatedAt(),
                "updatedAt", wallet.getUpdatedAt()
        ));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<Map<String, Object>>> getTransactionHistory(
            Authentication authentication,
            @RequestParam(required = false) TransactionType type
    ) {

        List<WalletTransaction> transactionHistory;

        if (type == null) {
            transactionHistory = walletService.getTransactionHistory(
                    authentication.getName()
            );
        } else {
            transactionHistory = walletService.getTransactionHistoryByType(
                    authentication.getName(),
                    type
            );
        }

        List<Map<String, Object>> transactions = transactionHistory
                .stream()
                .map(transaction -> Map.<String, Object>of(
                        "id", transaction.getId(),
                        "amount", transaction.getAmount(),
                        "currency", transaction.getCurrency(),
                        "type", transaction.getType(),
                        "status", transaction.getStatus(),
                        "createdAt", transaction.getCreatedAt()
                ))
                .toList();

        return ResponseEntity.ok(transactions);
    }

    @PostMapping("/deposit")
    public ResponseEntity<Map<String, Object>> deposit(
            Authentication authentication,
            @Valid @RequestBody DepositRequest request
    ) {
        Wallet wallet = walletService.deposit(authentication.getName(), request);

        return ResponseEntity.ok(Map.of(
                "message", "Deposit successful.",
                "walletId", wallet.getId(),
                "depositAmount", request.amount(),
                "newBalance", wallet.getBalance(),
                "currency", wallet.getCurrency()
        ));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<Map<String, Object>> withdraw(
            Authentication authentication,
            @Valid @RequestBody WithdrawalRequest request
    ) {
        Wallet wallet = walletService.withdraw(authentication.getName(), request);

        return ResponseEntity.ok(Map.of(
                "message", "Withdrawal successful.",
                "walletId", wallet.getId(),
                "withdrawalAmount", request.amount(),
                "newBalance", wallet.getBalance(),
                "currency", wallet.getCurrency()
        ));
    }

    @PostMapping("/transfer")
    public ResponseEntity<Map<String, Object>> transfer(
            Authentication authentication,
            @Valid @RequestBody TransferRequest request
    ) {
        Wallet wallet = walletService.transfer(
                authentication.getName(),
                request
        );

        return ResponseEntity.ok(Map.of(
                "message", "Transfer successful.",
                "recipientEmail", request.recipientEmail(),
                "transferAmount", request.amount(),
                "newBalance", wallet.getBalance(),
                "currency", wallet.getCurrency()
        ));
    }
}
