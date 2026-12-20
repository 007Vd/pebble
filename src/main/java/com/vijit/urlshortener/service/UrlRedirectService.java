package com.vijit.urlshortener.service;

import com.vijit.urlshortener.dto.UrlMappingResponse;

public interface UrlRedirectService {
    String getOriginalUrl(String shortCode);
    UrlMappingResponse getMappingDetails(String shortCode);
    void disableMapping(String shortCode);
}
