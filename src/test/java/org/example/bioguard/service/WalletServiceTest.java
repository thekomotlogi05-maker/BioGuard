
package org.example.bioguard.service;

import org.example.bioguard.dto.DepositRequest;
import org.example.bioguard.dto.TransferRequest;
import org.example.bioguard.dto.WithdrawalRequest;
import org.example.bioguard.entity.TransactionType;
import org.example.bioguard.entity.User;
import org.example.bioguard.entity.Wallet;
import org.example.bioguard.entity.WalletTransaction;
import org.example.bioguard.repository.UserRepository;
import org.example.bioguard.repository.WalletRepository;
import org.example.bioguard.repository.WalletTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private WalletTransactionRepository transactionRepository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private BiometricService biometricService;

    @Mock
    private TransactionLimitService transactionLimitService;
    @Mock
    private DailyTransactionLimitService dailyTransactionLimitService;

    @InjectMocks
    private WalletService walletService;

    private User sender;
    private User recipient;

    private Wallet senderWallet;
    private Wallet recipientWallet;

    private final String senderEmail = "sender@test.com";
    private final String recipientEmail = "recipient@test.com";

    @BeforeEach
    void setUp() throws Exception {

        sender = mock(User.class);
        recipient = mock(User.class);

        senderWallet = new Wallet();
        setGeneratedId(senderWallet);
        setBalance(senderWallet, "500.00");

        recipientWallet = new Wallet();
        setGeneratedId(recipientWallet);
        setBalance(recipientWallet, "100.00");
    }

    private void setGeneratedId(Wallet wallet) throws Exception {

        Field idField = Wallet.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(wallet, UUID.randomUUID());
    }

    private void setBalance(Wallet wallet, String amount) throws Exception {

        Field balanceField = Wallet.class.getDeclaredField("balance");
        balanceField.setAccessible(true);
        balanceField.set(wallet, new BigDecimal(amount));
    }

    @Test
    void depositSuccessfully() {

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(walletRepository.findByUser(sender))
                .thenReturn(Optional.of(senderWallet));

        DepositRequest request =
                new DepositRequest(new BigDecimal("200.00"));

        Wallet result = walletService.deposit(senderEmail, request);

        assertEquals(
                new BigDecimal("700.00"),
                result.getBalance()
        );

        verify(walletRepository).save(senderWallet);
        verify(transactionRepository).save(any());

        verify(auditLogService).logEvent(
                eq(senderEmail),
                eq("WALLET_DEPOSIT"),
                eq("WALLET"),
                any(),
                any(),
                eq("SUCCESS")
        );
    }

    @Test
    void withdrawSuccessfully() {

        when(sender.getId()).thenReturn(UUID.randomUUID());

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(walletRepository.findByUser(sender))
                .thenReturn(Optional.of(senderWallet));

        WithdrawalRequest request =
                new WithdrawalRequest(new BigDecimal("150.00"));

        Wallet result = walletService.withdraw(senderEmail, request);

        assertEquals(
                new BigDecimal("350.00"),
                result.getBalance()
        );

        verify(biometricService)
                .verifyBiometricForTransaction(sender.getId());

        verify(walletRepository).save(senderWallet);
        verify(transactionRepository).save(any());
    }

    @Test
    void withdrawRejectsInsufficientBalance() {

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(walletRepository.findByUser(sender))
                .thenReturn(Optional.of(senderWallet));

        WithdrawalRequest request =
                new WithdrawalRequest(new BigDecimal("600.00"));

        assertThrows(
                IllegalArgumentException.class,
                () -> walletService.withdraw(senderEmail, request)
        );

        assertEquals(
                new BigDecimal("500.00"),
                senderWallet.getBalance()
        );

        verify(transactionRepository, never()).save(any());
    }

    @Test
    void withdrawRejectsLockedAccount() {

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(sender.isAccountLocked()).thenReturn(true);

        WithdrawalRequest request =
                new WithdrawalRequest(new BigDecimal("50.00"));

        assertThrows(
                IllegalStateException.class,
                () -> walletService.withdraw(senderEmail, request)
        );

        verifyNoInteractions(biometricService);
        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void withdrawRejectsAmountAboveTransactionLimit() {

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        doThrow(new IllegalArgumentException(
                "Withdrawal exceeds the single transaction limit of R5,000."
        )).when(transactionLimitService)
                .validateWithdrawal(new BigDecimal("5000.01"));

        WithdrawalRequest request =
                new WithdrawalRequest(new BigDecimal("5000.01"));

        assertThrows(
                IllegalArgumentException.class,
                () -> walletService.withdraw(senderEmail, request)
        );

        verifyNoInteractions(biometricService);

        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transferSuccessfully() {

        when(sender.getId()).thenReturn(UUID.randomUUID());
        when(recipient.getId()).thenReturn(UUID.randomUUID());

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(userRepository.findByEmail(recipientEmail))
                .thenReturn(Optional.of(recipient));

        when(walletRepository.findByUser(sender))
                .thenReturn(Optional.of(senderWallet));

        when(walletRepository.findByUser(recipient))
                .thenReturn(Optional.of(recipientWallet));

        TransferRequest request =
                new TransferRequest(
                        recipientEmail,
                        new BigDecimal("100.00")
                );

        Wallet result = walletService.transfer(senderEmail, request);

        assertEquals(
                new BigDecimal("400.00"),
                result.getBalance()
        );

        assertEquals(
                new BigDecimal("200.00"),
                recipientWallet.getBalance()
        );

        verify(biometricService)
                .verifyBiometricForTransaction(sender.getId());

        verify(walletRepository, times(2)).save(any());
        verify(transactionRepository, times(2)).save(any());
    }

    @Test
    void transferRejectsLockedAccount() {

        when(sender.getId()).thenReturn(UUID.randomUUID());
        when(recipient.getId()).thenReturn(UUID.randomUUID());

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(userRepository.findByEmail(recipientEmail))
                .thenReturn(Optional.of(recipient));

        when(sender.isAccountLocked()).thenReturn(true);

        TransferRequest request =
                new TransferRequest(
                        recipientEmail,
                        new BigDecimal("50.00")
                );

        assertThrows(
                IllegalStateException.class,
                () -> walletService.transfer(senderEmail, request)
        );

        verifyNoInteractions(biometricService);
        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transferRejectsSelfTransfer() {

        UUID userId = UUID.randomUUID();

        when(sender.getId()).thenReturn(userId);
        when(recipient.getId()).thenReturn(userId);

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(userRepository.findByEmail(recipientEmail))
                .thenReturn(Optional.of(recipient));

        TransferRequest request =
                new TransferRequest(
                        recipientEmail,
                        new BigDecimal("50.00")
                );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> walletService.transfer(senderEmail, request)
        );

        assertEquals(
                "You cannot transfer money to yourself.",
                exception.getMessage()
        );

        verifyNoInteractions(biometricService);
        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transferRejectsInsufficientBalance() {

        when(sender.getId()).thenReturn(UUID.randomUUID());
        when(recipient.getId()).thenReturn(UUID.randomUUID());

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(userRepository.findByEmail(recipientEmail))
                .thenReturn(Optional.of(recipient));

        when(walletRepository.findByUser(sender))
                .thenReturn(Optional.of(senderWallet));

        when(walletRepository.findByUser(recipient))
                .thenReturn(Optional.of(recipientWallet));

        TransferRequest request =
                new TransferRequest(
                        recipientEmail,
                        new BigDecimal("600.00")
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> walletService.transfer(senderEmail, request)
        );

        assertEquals(
                new BigDecimal("500.00"),
                senderWallet.getBalance()
        );

        assertEquals(
                new BigDecimal("100.00"),
                recipientWallet.getBalance()
        );

        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transferRejectsDifferentCurrencies() throws Exception {

        when(sender.getId()).thenReturn(UUID.randomUUID());
        when(recipient.getId()).thenReturn(UUID.randomUUID());

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(userRepository.findByEmail(recipientEmail))
                .thenReturn(Optional.of(recipient));

        when(walletRepository.findByUser(sender))
                .thenReturn(Optional.of(senderWallet));

        when(walletRepository.findByUser(recipient))
                .thenReturn(Optional.of(recipientWallet));

        Field currencyField = Wallet.class.getDeclaredField("currency");
        currencyField.setAccessible(true);
        currencyField.set(recipientWallet, "USD");

        TransferRequest request =
                new TransferRequest(
                        recipientEmail,
                        new BigDecimal("100.00")
                );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> walletService.transfer(senderEmail, request)
        );

        assertEquals(
                "Cannot transfer between wallets with different currencies.",
                exception.getMessage()
        );

        assertEquals(
                new BigDecimal("500.00"),
                senderWallet.getBalance()
        );

        assertEquals(
                new BigDecimal("100.00"),
                recipientWallet.getBalance()
        );

        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transferRejectsAmountAboveTransactionLimit() {

        when(sender.getId()).thenReturn(UUID.randomUUID());
        when(recipient.getId()).thenReturn(UUID.randomUUID());

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(userRepository.findByEmail(recipientEmail))
                .thenReturn(Optional.of(recipient));

        doThrow(new IllegalArgumentException(
                "Transfer exceeds the single transaction limit of R10,000."
        )).when(transactionLimitService)
                .validateTransfer(new BigDecimal("10000.01"));

        TransferRequest request =
                new TransferRequest(
                        recipientEmail,
                        new BigDecimal("10000.01")
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> walletService.transfer(senderEmail, request)
        );

        verifyNoInteractions(biometricService);

        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void getTransactionHistorySuccessfully() {

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(walletRepository.findByUser(sender))
                .thenReturn(Optional.of(senderWallet));

        List<WalletTransaction> expectedTransactions =
                List.of(mock(WalletTransaction.class));

        when(transactionRepository
                .findByWalletOrderByCreatedAtDesc(senderWallet))
                .thenReturn(expectedTransactions);

        List<WalletTransaction> result =
                walletService.getTransactionHistory(senderEmail);

        assertEquals(1, result.size());
        assertSame(expectedTransactions.get(0), result.get(0));

        verify(transactionRepository)
                .findByWalletOrderByCreatedAtDesc(senderWallet);
    }

    @Test
    void getTransactionHistoryByTypeSuccessfully() {

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(walletRepository.findByUser(sender))
                .thenReturn(Optional.of(senderWallet));

        List<WalletTransaction> expectedTransactions =
                List.of(mock(WalletTransaction.class));

        when(transactionRepository
                .findByWalletAndTypeOrderByCreatedAtDesc(
                        senderWallet,
                        TransactionType.DEPOSIT
                ))
                .thenReturn(expectedTransactions);

        List<WalletTransaction> result =
                walletService.getTransactionHistoryByType(
                        senderEmail,
                        TransactionType.DEPOSIT
                );

        assertEquals(1, result.size());
        assertSame(expectedTransactions.get(0), result.get(0));

        verify(transactionRepository)
                .findByWalletAndTypeOrderByCreatedAtDesc(
                        senderWallet,
                        TransactionType.DEPOSIT
                );
    }

    @Test
    void withdrawSuccessfullyWithinDailyLimit() {

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(walletRepository.findByUser(sender))
                .thenReturn(Optional.of(senderWallet));

        when(sender.getId()).thenReturn(UUID.randomUUID());

        WithdrawalRequest request =
                new WithdrawalRequest(new BigDecimal("150.00"));

        walletService.withdraw(senderEmail, request);

        verify(dailyTransactionLimitService)
                .validateWithdrawal(senderWallet, new BigDecimal("150.00"));
    }

    @Test
    void withdrawRejectsAmountExceedingDailyLimit() {

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(walletRepository.findByUser(sender))
                .thenReturn(Optional.of(senderWallet));

        doThrow(new IllegalArgumentException(
                "Withdrawal exceeds the daily limit."
        )).when(dailyTransactionLimitService)
                .validateWithdrawal(senderWallet, new BigDecimal("150.00"));

        WithdrawalRequest request =
                new WithdrawalRequest(new BigDecimal("150.00"));

        assertThrows(
                IllegalArgumentException.class,
                () -> walletService.withdraw(senderEmail, request)
        );

        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
        verifyNoInteractions(biometricService);
    }

    @Test
    void transferSuccessfullyWithinDailyLimit() {

        when(sender.getId()).thenReturn(UUID.randomUUID());
        when(recipient.getId()).thenReturn(UUID.randomUUID());

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(userRepository.findByEmail(recipientEmail))
                .thenReturn(Optional.of(recipient));

        when(walletRepository.findByUser(sender))
                .thenReturn(Optional.of(senderWallet));

        when(walletRepository.findByUser(recipient))
                .thenReturn(Optional.of(recipientWallet));

        TransferRequest request =
                new TransferRequest(
                        recipientEmail,
                        new BigDecimal("100.00")
                );

        walletService.transfer(senderEmail, request);

        verify(dailyTransactionLimitService)
                .validateTransfer(senderWallet, new BigDecimal("100.00"));
    }

    @Test
    void transferRejectsAmountExceedingDailyLimit() {

        when(sender.getId()).thenReturn(UUID.randomUUID());
        when(recipient.getId()).thenReturn(UUID.randomUUID());

        when(userRepository.findByEmail(senderEmail))
                .thenReturn(Optional.of(sender));

        when(userRepository.findByEmail(recipientEmail))
                .thenReturn(Optional.of(recipient));

        when(walletRepository.findByUser(sender))
                .thenReturn(Optional.of(senderWallet));

        doThrow(new IllegalArgumentException(
                "Transfer exceeds the daily limit."
        )).when(dailyTransactionLimitService)
                .validateTransfer(senderWallet, new BigDecimal("100.00"));

        TransferRequest request =
                new TransferRequest(
                        recipientEmail,
                        new BigDecimal("100.00")
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> walletService.transfer(senderEmail, request)
        );

        verify(walletRepository, never()).save(any());
        verify(transactionRepository, never()).save(any());
        verifyNoInteractions(biometricService);
    }

}
