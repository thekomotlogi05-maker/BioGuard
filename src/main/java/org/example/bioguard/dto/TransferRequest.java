
package org.example.bioguard.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransferRequest(

        @NotBlank(message = "Recipient email is required.")
        @Email(message = "Please provide a valid recipient email address.")
        String recipientEmail,

        @NotNull(message = "Transfer amount is required.")
        @DecimalMin(
                value = "0.01",
                message = "Transfer amount must be greater than zero."
        )
        @Digits(
                integer = 17,
                fraction = 2,
                message = "Transfer amount can have at most 2 decimal places."
        )
        BigDecimal amount

) {}

