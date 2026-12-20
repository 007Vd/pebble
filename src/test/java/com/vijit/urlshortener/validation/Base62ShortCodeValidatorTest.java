package com.vijit.urlshortener.validation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Base62ShortCodeValidatorTest {

    private final Base62ShortCodeValidator validator = new Base62ShortCodeValidator();

    @Test
    void acceptsBase62CodesWithinLengthLimit() {
        assertTrue(validator.isValid("aB09z"));
        assertTrue(validator.isValid("0"));
    }

    @Test
    void rejectsInvalidCodes() {
        assertFalse(validator.isValid(null));
        assertFalse(validator.isValid(""));
        assertFalse(validator.isValid("abc-123"));
        assertFalse(validator.isValid("this-code-is-way-too-long"));
    }
}
