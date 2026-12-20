package com.vijit.urlshortener.validation;

import com.vijit.urlshortener.encoder.Base62ShortCodeEncoder;
import org.springframework.stereotype.Component;

@Component
public class Base62ShortCodeValidator implements ShortCodeValidator {

    private static final int MIN_LENGTH = 1;
    private static final int MAX_LENGTH = 16;

    @Override
    public boolean isValid(String shortCode) {
        if (shortCode == null || shortCode.length() < MIN_LENGTH || shortCode.length() > MAX_LENGTH) {
            return false;
        }
        for (int i = 0; i < shortCode.length(); i++) {
            if (Base62ShortCodeEncoder.ALPHABET.indexOf(shortCode.charAt(i)) < 0) {
                return false;
            }
        }
        return true;
    }
}
