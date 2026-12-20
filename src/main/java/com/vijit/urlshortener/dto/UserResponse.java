package com.vijit.urlshortener.dto;

import java.time.Instant;

public record UserResponse(Long id, String username, String email, Instant creationTime) {
}
