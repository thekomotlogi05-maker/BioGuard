
package org.example.bioguard.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

@Service
public class TransactionLimitService {

    @Value("${bioguard.transaction-limits.max-withdrawal:5000.00}")
    private BigDecimal maxWithdrawal = new BigDecimal("5000.00");

    @Value("${bioguard.transaction-limits.max-transfer:10000.00}")
    private BigDecimal maxTransfer = new BigDecimal("10000.00");

    public void validateWithdrawal(BigDecimal amount) {

        if (amount.compareTo(maxWithdrawal) > 0) {
            throw new IllegalArgumentException(
                    "Withdrawal exceeds the single transaction limit of R"
                            + formatLimit(maxWithdrawal) + "."
            );
        }
    }

    public void validateTransfer(BigDecimal amount) {

        if (amount.compareTo(maxTransfer) > 0) {
            throw new IllegalArgumentException(
                    "Transfer exceeds the single transaction limit of R"
                            + formatLimit(maxTransfer) + "."
            );
        }
    }

    private String formatLimit(BigDecimal amount) {

        NumberFormat formatter = NumberFormat.getNumberInstance(Locale.US);

        formatter.setMinimumFractionDigits(0);
        formatter.setMaximumFractionDigits(0);
        formatter.setGroupingUsed(true);

        return formatter.format(amount);
    }
}
