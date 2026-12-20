package com.vijit.urlshortener.cache;

import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class InMemoryUrlCache implements UrlCache {

    private final ConcurrentMap<String, CachedUrl> entries = new ConcurrentHashMap<>();

    @Override
    public void put(String shortCode, CachedUrl value) {
        entries.put(shortCode, value);
    }

    @Override
    public Optional<CachedUrl> get(String shortCode) {
        return Optional.ofNullable(entries.get(shortCode));
    }

    @Override
    public void evict(String shortCode) {
        entries.remove(shortCode);
    }
}
