package com.vijit.urlshortener.cache;

import java.time.Instant;

public record CachedUrl(String originalUrl, Instant expiryTime) {
}
