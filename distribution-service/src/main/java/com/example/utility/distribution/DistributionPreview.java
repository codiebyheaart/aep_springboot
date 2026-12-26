package com.example.utility.distribution;

import java.util.UUID;

public record DistributionPreview(UUID readingId, String destination, String status, Reading reading) {
}

