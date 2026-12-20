package com.vijit.urlshortener.service;

import com.vijit.urlshortener.dto.ShortenUrlRequest;
import com.vijit.urlshortener.dto.ShortenUrlResponse;

public interface UrlGenerationService {
    ShortenUrlResponse generateShortUrl(ShortenUrlRequest request);
}
