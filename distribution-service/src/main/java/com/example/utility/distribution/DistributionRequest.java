package com.example.utility.distribution;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record DistributionRequest(@NotNull UUID readingId, @NotBlank String destination) {
}

