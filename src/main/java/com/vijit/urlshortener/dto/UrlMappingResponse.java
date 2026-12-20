package com.vijit.urlshortener.dto;

import com.vijit.urlshortener.enumtype.UrlStatus;

import java.time.Instant;

public record UrlMappingResponse(
        Long mappingId,
        String shortCode,
        String shortUrl,
        String originalUrl,
        Long userId,
        Instant creationTime,
        Instant expiryTime,
        UrlStatus status
) {
}
