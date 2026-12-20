package com.vijit.urlshortener.cache;

import java.util.Optional;

public interface UrlCache {
    void put(String shortCode, CachedUrl value);
    Optional<CachedUrl> get(String shortCode);
    void evict(String shortCode);
}
