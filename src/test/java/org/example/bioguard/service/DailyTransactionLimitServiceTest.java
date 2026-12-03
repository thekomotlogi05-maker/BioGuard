
package org.example.bioguard.service;

import org.example.bioguard.entity.TransactionDirection;
import org.example.bioguard.entity.TransactionStatus;
import org.example.bioguard.entity.TransactionType;
import org.example.bioguard.entity.Wallet;
import org.example.bioguard.repository.WalletTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DailyTransactionLimitServiceTest {

    private WalletTransactionRepository transactionRepository;
    private DailyTransactionLimitService dailyLimitService;
    private Wallet wallet;

    private static final ZoneId SA_TIME =
            ZoneId.of("Africa/Johannesburg");

    @BeforeEach
    void setUp() {
        transactionRepository = mock(WalletTransactionRepository.class);

        dailyLimitService = new DailyTransactionLimitService(
                transactionRepository,
                new BigDecimal("10000.00"),
                new BigDecimal("20000.00")
        );

        wallet = mock(Wallet.class);
    }

    @Test
    void withdrawalWithinDailyLimitIsAccepted() {
        when(transactionRepository.getCompletedTransactionTotal(
                any(), any(), any(), any(), any(), any()
        )).thenReturn(new BigDecimal("9000.00"));

        assertDoesNotThrow(() ->
                dailyLimitService.validateWithdrawal(
                        wallet, new BigDecimal("1000.00")
                )
        );
    }

    @Test
    void withdrawalAboveDailyLimitIsRejected() {
        when(transactionRepository.getCompletedTransactionTotal(
                any(), any(), any(), any(), any(), any()
        )).thenReturn(new BigDecimal("9000.00"));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> dailyLimitService.validateWithdrawal(
                        wallet, new BigDecimal("1000.01")
                )
        );

        assertTrue(exception.getMessage().contains("daily limit"));
    }

    @Test
    void transferWithinDailyLimitIsAccepted() {
        when(transactionRepository.getCompletedTransactionTotal(
                any(), any(), any(), any(), any(), any()
        )).thenReturn(new BigDecimal("19000.00"));

        assertDoesNotThrow(() ->
                dailyLimitService.validateTransfer(
                        wallet, new BigDecimal("1000.00")
                )
        );
    }

    @Test
    void transferAboveDailyLimitIsRejected() {
        when(transactionRepository.getCompletedTransactionTotal(
                any(), any(), any(), any(), any(), any()
        )).thenReturn(new BigDecimal("19000.00"));

        assertThrows(
                IllegalArgumentException.class,
                () -> dailyLimitService.validateTransfer(
                        wallet, new BigDecimal("1000.01")
                )
        );
    }

    @Test
    void incomingTransactionsAreNotCountedAgainstOutgoingLimit() {
        when(transactionRepository.getCompletedTransactionTotal(
                any(), any(), any(), any(), any(), any()
        )).thenReturn(BigDecimal.ZERO);

        assertDoesNotThrow(() ->
                dailyLimitService.validateTransfer(
                        wallet, new BigDecimal("20000.00")
                )
        );

        verify(transactionRepository).getCompletedTransactionTotal(
                eq(wallet),
                eq(TransactionType.TRANSFER),
                eq(TransactionStatus.COMPLETED),
                eq(TransactionDirection.OUTGOING),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        );
    }

    @Test
    void queryUsesSouthAfricanCalendarDay() {
        when(transactionRepository.getCompletedTransactionTotal(
                any(), any(), any(), any(), any(), any()
        )).thenReturn(BigDecimal.ZERO);

        dailyLimitService.validateWithdrawal(
                wallet, new BigDecimal("100.00")
        );

        LocalDate today = LocalDate.now(SA_TIME);

        verify(transactionRepository).getCompletedTransactionTotal(
                eq(wallet),
                eq(TransactionType.WITHDRAWAL),
                eq(TransactionStatus.COMPLETED),
                eq(TransactionDirection.OUTGOING),
                eq(today.atStartOfDay()),
                eq(today.plusDays(1).atStartOfDay())
        );
    }
}
