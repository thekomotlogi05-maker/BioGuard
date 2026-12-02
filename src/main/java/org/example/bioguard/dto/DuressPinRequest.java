
package org.example.bioguard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record DuressPinRequest(

        @NotBlank(message = "Duress PIN is required.")
        @Pattern(
                regexp = "\\d{6}",
                message = "Duress PIN must contain exactly 6 digits."
        )
        String pin

) {
}
