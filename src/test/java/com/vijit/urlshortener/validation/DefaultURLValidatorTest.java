package com.vijit.urlshortener.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultURLValidatorTest {

    private final DefaultURLValidator validator = new DefaultURLValidator();

    @Test
    void acceptsAbsoluteHttpAndHttpsUrls() {
        assertTrue(validator.isValid("https://example.com/path?q=java"));
        assertTrue(validator.isValid("http://localhost:8080/health"));
    }

    @Test
    void rejectsMalformedOrUnsupportedUrls() {
        assertFalse(validator.isValid(null));
        assertFalse(validator.isValid("   "));
        assertFalse(validator.isValid("example.com"));
        assertFalse(validator.isValid("ftp://example.com/file"));
        assertFalse(validator.isValid("https:///missing-host"));
        assertFalse(validator.isValid("https://exa mple.com"));
    }
}
