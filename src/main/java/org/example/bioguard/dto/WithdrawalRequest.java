
package org.example.bioguard.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record WithdrawalRequest(

        @NotNull(message = "Withdrawal amount is required.")
        @DecimalMin(value = "0.01", message = "Withdrawal amount must be greater than zero.")
        @Digits(
                integer = 17,
                fraction = 2,
                message = "Withdrawal amount can have at most 2 decimal places."
        )
        BigDecimal amount

) {}
