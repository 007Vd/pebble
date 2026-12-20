package com.vijit.urlshortener.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record ShortenUrlRequest(
        @NotBlank(message = "originalUrl is required")
        @Size(max = 2048, message = "originalUrl must not exceed 2048 characters")
        String originalUrl,
        Long userId,
        @Future(message = "expiryTime must be in the future")
        Instant expiryTime
) {
}
