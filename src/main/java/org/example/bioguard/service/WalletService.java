
package org.example.bioguard.service;

import org.example.bioguard.dto.DepositRequest;
import org.example.bioguard.dto.TransferRequest;
import org.example.bioguard.dto.WithdrawalRequest;
import org.example.bioguard.entity.*;
import org.example.bioguard.repository.UserRepository;
import org.example.bioguard.repository.WalletRepository;
import org.example.bioguard.repository.WalletTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserRepository userRepository;
    private final WalletTransactionRepository transactionRepository;
    private final AuditLogService auditLogService;
    private final BiometricService biometricService;
    private final TransactionLimitService transactionLimitService;

    public WalletService(
            WalletRepository walletRepository,
            UserRepository userRepository,
            WalletTransactionRepository transactionRepository,
            AuditLogService auditLogService,
            BiometricService biometricService,
            TransactionLimitService transactionLimitService
    ) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.auditLogService = auditLogService;
        this.biometricService = biometricService;
        this.transactionLimitService = transactionLimitService;
    }

    @Transactional
    public Wallet createWallet(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        if (walletRepository.existsByUser(user)) {
            throw new IllegalStateException("This user already has a wallet.");
        }

        Wallet wallet = new Wallet();
        wallet.setUser(user);

        Wallet savedWallet = walletRepository.save(wallet);

        auditLogService.logEvent(
                email,
                "WALLET_CREATED",
                "WALLET",
                savedWallet.getId().toString(),
                "User created a new wallet.",
                "SUCCESS"
        );

        return savedWallet;
    }

    @Transactional(readOnly = true)
    public Wallet getWallet(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        return walletRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Wallet not found for this user."
                ));
    }

    @Transactional(readOnly = true)
    public List<WalletTransaction> getTransactionHistory(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        Wallet wallet = walletRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Wallet not found for this user."
                ));

        return transactionRepository.findByWalletOrderByCreatedAtDesc(wallet);
    }

    // Retrieve only the authenticated user's transactions of the selected type.
    @Transactional(readOnly = true)
    public List<WalletTransaction> getTransactionHistoryByType(
            String email,
            TransactionType type
    ) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        Wallet wallet = walletRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Wallet not found for this user."
                ));

        return transactionRepository.findByWalletAndTypeOrderByCreatedAtDesc(
                wallet,
                type
        );
    }

    @Transactional
    public Wallet deposit(String email, DepositRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        Wallet wallet = walletRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Wallet not found for this user."
                ));

        wallet.setBalance(wallet.getBalance().add(request.amount()));
        walletRepository.save(wallet);

        WalletTransaction transaction = new WalletTransaction();
        transaction.setWallet(wallet);
        transaction.setType(TransactionType.DEPOSIT);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setAmount(request.amount());
        transaction.setCurrency(wallet.getCurrency());

        transactionRepository.save(transaction);

        auditLogService.logEvent(
                email,
                "WALLET_DEPOSIT",
                "WALLET",
                wallet.getId().toString(),
                "Deposited " + request.amount() + " " + wallet.getCurrency(),
                "SUCCESS"
        );

        return wallet;
    }

    @Transactional
    public Wallet withdraw(String email, WithdrawalRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        ensureAccountIsNotLocked(user);

        // Enforce the single-withdrawal transaction limit.
        transactionLimitService.validateWithdrawal(request.amount());

        biometricService.verifyBiometricForTransaction(user.getId());

        Wallet wallet = walletRepository.findByUser(user)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Wallet not found for this user."
                ));

        if (wallet.getBalance().compareTo(request.amount()) < 0) {
            throw new IllegalArgumentException("Insufficient wallet balance.");
        }

        wallet.setBalance(wallet.getBalance().subtract(request.amount()));
        walletRepository.save(wallet);

        WalletTransaction transaction = new WalletTransaction();
        transaction.setWallet(wallet);
        transaction.setType(TransactionType.WITHDRAWAL);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setAmount(request.amount());
        transaction.setCurrency(wallet.getCurrency());

        transactionRepository.save(transaction);

        auditLogService.logEvent(
                email,
                "WALLET_WITHDRAWAL",
                "WALLET",
                wallet.getId().toString(),
                "Withdrew " + request.amount() + " " + wallet.getCurrency(),
                "SUCCESS"
        );

        return wallet;
    }

    @Transactional
    public Wallet transfer(String senderEmail, TransferRequest request) {

        User sender = userRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Sender account not found."
                ));

        User recipient = userRepository.findByEmail(request.recipientEmail())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Recipient account not found."
                ));

        if (sender.getId().equals(recipient.getId())) {
            throw new IllegalArgumentException(
                    "You cannot transfer money to yourself."
            );
        }

        ensureAccountIsNotLocked(sender);

        // Enforce the single-transfer transaction limit.
        transactionLimitService.validateTransfer(request.amount());

        biometricService.verifyBiometricForTransaction(sender.getId());

        Wallet senderWallet = walletRepository.findByUser(sender)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Sender wallet not found."
                ));

        Wallet recipientWallet = walletRepository.findByUser(recipient)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Recipient wallet not found."
                ));

        if (senderWallet.getBalance().compareTo(request.amount()) < 0) {
            throw new IllegalArgumentException(
                    "Insufficient wallet balance."
            );
        }

        if (!senderWallet.getCurrency().equals(recipientWallet.getCurrency())) {
            throw new IllegalArgumentException(
                    "Cannot transfer between wallets with different currencies."
            );
        }

        senderWallet.setBalance(
                senderWallet.getBalance().subtract(request.amount())
        );

        recipientWallet.setBalance(
                recipientWallet.getBalance().add(request.amount())
        );

        walletRepository.save(senderWallet);
        walletRepository.save(recipientWallet);

        WalletTransaction senderTransaction = new WalletTransaction();
        senderTransaction.setWallet(senderWallet);
        senderTransaction.setType(TransactionType.TRANSFER);
        senderTransaction.setStatus(TransactionStatus.COMPLETED);
        senderTransaction.setAmount(request.amount());
        senderTransaction.setCurrency(senderWallet.getCurrency());

        transactionRepository.save(senderTransaction);

        WalletTransaction recipientTransaction = new WalletTransaction();
        recipientTransaction.setWallet(recipientWallet);
        recipientTransaction.setType(TransactionType.TRANSFER);
        recipientTransaction.setStatus(TransactionStatus.COMPLETED);
        recipientTransaction.setAmount(request.amount());
        recipientTransaction.setCurrency(recipientWallet.getCurrency());

        transactionRepository.save(recipientTransaction);

        auditLogService.logEvent(
                senderEmail,
                "WALLET_TRANSFER",
                "WALLET",
                senderWallet.getId().toString(),
                "Transferred " + request.amount() + " "
                        + senderWallet.getCurrency()
                        + " to " + request.recipientEmail()
                        + ". Recipient wallet ID: "
                        + recipientWallet.getId(),
                "SUCCESS"
        );

        return senderWallet;
    }

    private void ensureAccountIsNotLocked(User user) {

        if (user.isAccountLocked()) {
            throw new IllegalStateException(
                    "Transaction blocked. Your account is under security lockdown."
            );
        }
    }
}
