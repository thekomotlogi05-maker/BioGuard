
package org.example.bioguard.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class TransactionLimitServiceTest {

    private TransactionLimitService transactionLimitService;

    @BeforeEach
    void setUp() {
        transactionLimitService = new TransactionLimitService();
    }

    @Test
    void withdrawalWithinLimitIsAccepted() {
        assertDoesNotThrow(() ->
                transactionLimitService.validateWithdrawal(
                        new BigDecimal("5000.00")
                )
        );
    }

    @Test
    void withdrawalAboveLimitIsRejected() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> transactionLimitService.validateWithdrawal(
                        new BigDecimal("5000.01")
                )
        );

        assertEquals(
                "Withdrawal exceeds the single transaction limit of R5,000.",
                exception.getMessage()
        );
    }

    @Test
    void transferWithinLimitIsAccepted() {
        assertDoesNotThrow(() ->
                transactionLimitService.validateTransfer(
                        new BigDecimal("10000.00")
                )
        );
    }

    @Test
    void transferAboveLimitIsRejected() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> transactionLimitService.validateTransfer(
                        new BigDecimal("10000.01")
                )
        );

        assertEquals(
                "Transfer exceeds the single transaction limit of R10,000.",
                exception.getMessage()
        );
    }
}
