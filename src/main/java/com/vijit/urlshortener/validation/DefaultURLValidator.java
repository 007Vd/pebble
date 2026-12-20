package com.vijit.urlshortener.validation;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

@Component
public class DefaultURLValidator implements URLValidator {

    private static final int MAX_URL_LENGTH = 2048;

    @Override
    public boolean isValid(String value) {
        if (value == null || value.isBlank() || value.length() > MAX_URL_LENGTH) {
            return false;
        }

        try {
            URI uri = new URI(value.trim()).parseServerAuthority();
            String scheme = uri.getScheme();
            return uri.isAbsolute()
                    && scheme != null
                    && (scheme.toLowerCase(Locale.ROOT).equals("http")
                        || scheme.toLowerCase(Locale.ROOT).equals("https"))
                    && uri.getHost() != null
                    && !uri.getHost().isBlank();
        } catch (URISyntaxException | IllegalArgumentException exception) {
            return false;
        }
    }
}
