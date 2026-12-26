package com.example.utility.meter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Reading(
        UUID id,
        String meterId,
        BigDecimal readingKwh,
        Instant readAt,
        String sourceSystem) {
}

