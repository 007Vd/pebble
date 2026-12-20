package com.vijit.urlshortener.service.impl;

import com.vijit.urlshortener.dto.ShortenUrlRequest;
import com.vijit.urlshortener.dto.ShortenUrlResponse;
import com.vijit.urlshortener.entity.Url;
import com.vijit.urlshortener.entity.UrlMapping;
import com.vijit.urlshortener.entity.User;
import com.vijit.urlshortener.encoder.ShortCodeEncoder;
import com.vijit.urlshortener.exception.InvalidUrlException;
import com.vijit.urlshortener.exception.ResourceNotFoundException;
import com.vijit.urlshortener.repository.UrlMappingRepository;
import com.vijit.urlshortener.repository.UrlRepository;
import com.vijit.urlshortener.repository.UserRepository;
import com.vijit.urlshortener.service.UrlGenerationService;
import com.vijit.urlshortener.validation.ShortCodeValidator;
import com.vijit.urlshortener.validation.URLValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class UrlGenerationServiceImpl implements UrlGenerationService {

    private final URLValidator urlValidator;
    private final ShortCodeEncoder shortCodeEncoder;
    private final ShortCodeValidator shortCodeValidator;
    private final UrlRepository urlRepository;
    private final UrlMappingRepository urlMappingRepository;
    private final UserRepository userRepository;
    private final String baseUrl;

    public UrlGenerationServiceImpl(
            URLValidator urlValidator,
            ShortCodeEncoder shortCodeEncoder,
            ShortCodeValidator shortCodeValidator,
            UrlRepository urlRepository,
            UrlMappingRepository urlMappingRepository,
            UserRepository userRepository,
            @Value("${app.base-url}") String baseUrl
    ) {
        this.urlValidator = urlValidator;
        this.shortCodeEncoder = shortCodeEncoder;
        this.shortCodeValidator = shortCodeValidator;
        this.urlRepository = urlRepository;
        this.urlMappingRepository = urlMappingRepository;
        this.userRepository = userRepository;
        this.baseUrl = baseUrl.replaceAll("/+$", "");
    }

    @Override
    @Transactional
    public ShortenUrlResponse generateShortUrl(ShortenUrlRequest request) {
        if (!urlValidator.isValid(request.originalUrl())) {
            throw new InvalidUrlException("originalUrl must be a valid absolute HTTP or HTTPS URL");
        }
        if (request.expiryTime() != null && !request.expiryTime().isAfter(Instant.now())) {
            throw new InvalidUrlException("expiryTime must be in the future");
        }

        User user = null;
        if (request.userId() != null) {
            user = userRepository.findById(request.userId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + request.userId()));
        }

        // Persist the original URL first so its database-generated ID is available.
        Url url = urlRepository.save(new Url(request.originalUrl().trim()));

        // Allocate the mapping ID from PostgreSQL before inserting the mapping row.
        Long mappingId = urlMappingRepository.nextMappingId();
        String shortCode = shortCodeEncoder.encode(mappingId);
        if (!shortCodeValidator.isValid(shortCode)) {
            throw new IllegalStateException("Encoder generated an invalid short code");
        }

        UrlMapping mapping = new UrlMapping(
                mappingId,
                url,
                user,
                shortCode,
                request.expiryTime()
        );
        urlMappingRepository.save(mapping);

        return new ShortenUrlResponse(
                mappingId,
                shortCode,
                baseUrl + "/" + shortCode,
                url.getOriginalUrl(),
                mapping.getCreationTime() == null ? Instant.now() : mapping.getCreationTime(),
                mapping.getExpiryTime()
        );
    }
}
