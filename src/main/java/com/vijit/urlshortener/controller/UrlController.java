package com.vijit.urlshortener.controller;

import com.vijit.urlshortener.dto.ShortenUrlRequest;
import com.vijit.urlshortener.dto.ShortenUrlResponse;
import com.vijit.urlshortener.dto.UrlMappingResponse;
import com.vijit.urlshortener.service.UrlGenerationService;
import com.vijit.urlshortener.service.UrlRedirectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class UrlController {

    private final UrlGenerationService urlGenerationService;
    private final UrlRedirectService urlRedirectService;

    public UrlController(UrlGenerationService urlGenerationService, UrlRedirectService urlRedirectService) {
        this.urlGenerationService = urlGenerationService;
        this.urlRedirectService = urlRedirectService;
    }

    @PostMapping("/api/v1/urls")
    public ResponseEntity<ShortenUrlResponse> createShortUrl(@Valid @RequestBody ShortenUrlRequest request) {
        ShortenUrlResponse response = urlGenerationService.generateShortUrl(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/v1/urls/{shortCode}")
    public ResponseEntity<UrlMappingResponse> getUrlDetails(@PathVariable String shortCode) {
        return ResponseEntity.ok(urlRedirectService.getMappingDetails(shortCode));
    }

    @PatchMapping("/api/v1/urls/{shortCode}/disable")
    public ResponseEntity<Void> disableShortUrl(@PathVariable String shortCode) {
        urlRedirectService.disableMapping(shortCode);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        String originalUrl = urlRedirectService.getOriginalUrl(shortCode);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, URI.create(originalUrl).toASCIIString())
                .build();
    }
}
