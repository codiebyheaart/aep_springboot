package com.example.utility.meter;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

public record ReadingRequest(
        @NotBlank String meterId,
        @NotNull @DecimalMin("0.0") BigDecimal readingKwh,
        @NotNull Instant readAt,
        @NotBlank String sourceSystem) {
}

