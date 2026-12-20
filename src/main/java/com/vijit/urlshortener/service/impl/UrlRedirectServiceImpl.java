package com.vijit.urlshortener.service.impl;

import com.vijit.urlshortener.cache.CachedUrl;
import com.vijit.urlshortener.cache.UrlCache;
import com.vijit.urlshortener.dto.UrlMappingResponse;
import com.vijit.urlshortener.entity.UrlMapping;
import com.vijit.urlshortener.enumtype.UrlStatus;
import com.vijit.urlshortener.exception.ResourceNotFoundException;
import com.vijit.urlshortener.exception.UrlUnavailableException;
import com.vijit.urlshortener.repository.UrlMappingRepository;
import com.vijit.urlshortener.service.UrlRedirectService;
import com.vijit.urlshortener.validation.ShortCodeValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class UrlRedirectServiceImpl implements UrlRedirectService {

    private final UrlMappingRepository urlMappingRepository;
    private final ShortCodeValidator shortCodeValidator;
    private final UrlCache urlCache;
    private final String baseUrl;

    public UrlRedirectServiceImpl(
            UrlMappingRepository urlMappingRepository,
            ShortCodeValidator shortCodeValidator,
            UrlCache urlCache,
            @Value("${app.base-url}") String baseUrl
    ) {
        this.urlMappingRepository = urlMappingRepository;
        this.shortCodeValidator = shortCodeValidator;
        this.urlCache = urlCache;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    @Override
    @Transactional(noRollbackFor = UrlUnavailableException.class)
    public String getOriginalUrl(String shortCode) {
        validateShortCode(shortCode);
        Instant now = Instant.now();

        var cached = urlCache.get(shortCode);
        if (cached.isPresent()) {
            CachedUrl value = cached.get();
            if (value.expiryTime() == null || value.expiryTime().isAfter(now)) {
                return value.originalUrl();
            }
            urlCache.evict(shortCode);
        }

        UrlMapping mapping = findUsableMapping(shortCode, now);
        String originalUrl = mapping.getUrl().getOriginalUrl();
        urlCache.put(shortCode, new CachedUrl(originalUrl, mapping.getExpiryTime()));
        return originalUrl;
    }

    @Override
    @Transactional(readOnly = true)
    public UrlMappingResponse getMappingDetails(String shortCode) {
        validateShortCode(shortCode);
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));
        return toResponse(mapping);
    }

    @Override
    @Transactional
    public void disableMapping(String shortCode) {
        validateShortCode(shortCode);
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));
        mapping.disable();
        urlCache.evict(shortCode);
    }

    private UrlMapping findUsableMapping(String shortCode, Instant now) {
        UrlMapping mapping = urlMappingRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("Short URL not found"));

        if (mapping.getStatus() == UrlStatus.DISABLED) {
            throw new UrlUnavailableException("This short URL has been disabled");
        }
        if (mapping.getStatus() == UrlStatus.EXPIRED || mapping.isExpiredAt(now)) {
            if (mapping.getStatus() != UrlStatus.EXPIRED) {
                mapping.markExpired();
            }
            urlCache.evict(shortCode);
            throw new UrlUnavailableException("This short URL has expired");
        }
        if (!mapping.isActive()) {
            throw new UrlUnavailableException("This short URL is not active");
        }
        return mapping;
    }

    private void validateShortCode(String shortCode) {
        if (!shortCodeValidator.isValid(shortCode)) {
            throw new ResourceNotFoundException("Short URL not found");
        }
    }

    private UrlMappingResponse toResponse(UrlMapping mapping) {
        Long userId = mapping.getUser() == null ? null : mapping.getUser().getId();
        return new UrlMappingResponse(
                mapping.getId(),
                mapping.getShortCode(),
                baseUrl + "/" + mapping.getShortCode(),
                mapping.getUrl().getOriginalUrl(),
                userId,
                mapping.getCreationTime(),
                mapping.getExpiryTime(),
                mapping.getStatus()
        );
    }
}
