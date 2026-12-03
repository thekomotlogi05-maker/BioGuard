
package org.example.bioguard.service;

import org.example.bioguard.entity.TransactionDirection;
import org.example.bioguard.entity.TransactionStatus;
import org.example.bioguard.entity.TransactionType;
import org.example.bioguard.entity.Wallet;
import org.example.bioguard.repository.WalletTransactionRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class DailyTransactionLimitService {

    private static final ZoneId SOUTH_AFRICAN_TIME =
            ZoneId.of("Africa/Johannesburg");

    private final WalletTransactionRepository transactionRepository;

    private final BigDecimal dailyWithdrawalLimit;
    private final BigDecimal dailyTransferLimit;

    public DailyTransactionLimitService(
            WalletTransactionRepository transactionRepository,
            @Value("${bioguard.transaction-limits.daily-withdrawal:10000.00}")
            BigDecimal dailyWithdrawalLimit,
            @Value("${bioguard.transaction-limits.daily-transfer:20000.00}")
            BigDecimal dailyTransferLimit
    ) {
        this.transactionRepository = transactionRepository;
        this.dailyWithdrawalLimit = dailyWithdrawalLimit;
        this.dailyTransferLimit = dailyTransferLimit;
    }

    public void validateWithdrawal(Wallet wallet, BigDecimal amount) {
        validateDailyLimit(
                wallet,
                TransactionType.WITHDRAWAL,
                amount,
                dailyWithdrawalLimit,
                "Withdrawal"
        );
    }

    public void validateTransfer(Wallet wallet, BigDecimal amount) {
        validateDailyLimit(
                wallet,
                TransactionType.TRANSFER,
                amount,
                dailyTransferLimit,
                "Transfer"
        );
    }

    private void validateDailyLimit(
            Wallet wallet,
            TransactionType type,
            BigDecimal amount,
            BigDecimal dailyLimit,
            String transactionName
    ) {

        LocalDate today = LocalDate.now(SOUTH_AFRICAN_TIME);

        LocalDateTime startOfDay = today.atStartOfDay();

        LocalDateTime startOfNextDay =
                today.plusDays(1).atStartOfDay();

        BigDecimal completedTotal =
                transactionRepository.getCompletedTransactionTotal(
                        wallet,
                        type,
                        TransactionStatus.COMPLETED,
                        TransactionDirection.OUTGOING,
                        startOfDay,
                        startOfNextDay
                );

        BigDecimal projectedTotal = completedTotal.add(amount);

        if (projectedTotal.compareTo(dailyLimit) > 0) {

            BigDecimal remaining =
                    dailyLimit.subtract(completedTotal)
                            .max(BigDecimal.ZERO);

            throw new IllegalArgumentException(
                    transactionName
                            + " exceeds the daily limit of R"
                            + dailyLimit.toPlainString()
                            + ". Remaining daily allowance: R"
                            + remaining.toPlainString()
                            + "."
            );
        }
    }
}
