package com.vijit.urlshortener.dto;

import java.time.Instant;

public record ShortenUrlResponse(
        Long mappingId,
        String shortCode,
        String shortUrl,
        String originalUrl,
        Instant creationTime,
        Instant expiryTime
) {
}
